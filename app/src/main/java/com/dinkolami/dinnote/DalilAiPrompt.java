package com.dinkolami.dinnote;

/** Builds a standalone online research request without assuming a source posting. */
final class DalilAiPrompt {
    static final String[] LABELS={"Semua jenis dalil","Ayat al-Quran","Hadis Nabi","Atsar sahabat / tabi‘in","Kalam ulama"};
    static final String[] COUNTS={"3 dalil","5 dalil","10 dalil"};
    static final int DEFAULT_COUNT=1,MAX_TOPIC=2000;
    private static final int[] LIMIT={3,5,10};
    private static final String HEADER="CARIAN DALIL AI DINNOTE";
    private static final String TOPIC="\n\nTOPIK KAJIAN:\n";
    private DalilAiPrompt(){}
    static String topicError(String topic){
        if(topic==null||topic.trim().isEmpty())return "Masukkan tajuk atau persoalan";
        if(topic.length()>MAX_TOPIC)return "Tajuk melebihi "+MAX_TOPIC+" aksara";
        return null;
    }
    static String build(String topic,int type,int count){
        String error=topicError(topic);if(error!=null)throw new IllegalArgumentException(error);
        if(type<0||type>=LABELS.length||count<0||count>=LIMIT.length)throw new IllegalArgumentException("Pilihan carian tidak sah");
        String kind=type==0?"ayat al-Quran, hadis, atsar dan kalam ulama yang sesuai":LABELS[type];
        return HEADER+"\n"
            +"Cari sehingga "+LIMIT[count]+" dalil yang benar-benar berkaitan dengan topik berikut. Jenis: "+kind+". Jangan paksa cukup bilangan jika sumber tidak dapat disahkan. "
            +"Gunakan carian online jika tersedia, utamakan sumber primer dan naskhah kitab yang berautoriti seperti Syamilah. Bezakan teks yang disemak daripada cadangan yang belum disahkan; jika tidak dapat menyemak naskhah, nyatakan batasan. "
            +"Jawab dalam Bahasa Melayu. Untuk setiap dalil, berikan lafaz Arab asal (baris penuh jika yakin), terjemahan, syarah ringkas yang relevan, dan sumber dengan pautan tepat jika tersedia. "
            +"Untuk al-Quran nyatakan nama surah dan nombor ayat. Untuk hadis nyatakan perawi, kitab/nombor hadis dan penilaian ulama yang dapat disahkan; bezakan hadis daripada atsar. Untuk atsar dan kalam ulama nyatakan tokoh, kitab, jilid/halaman mengikut edisi jika disahkan. "
            +"Jika ada isu fiqh, nyatakan pandangan mazhab Syafi‘i dan khilaf yang relevan. Jangan mereka-reka lafaz, sanad, rujukan, halaman, status hadis atau pautan. Asingkan huraian AI daripada nukilan asal. "
            +"Susun setiap dalil secara berasingan: ## Tajuk ringkas, teks Arab, ## Terjemahan, ## Syarah Ringkas, Sumber: rujukan. Elakkan jadual."
            +"\n\n"+AiStudyPrompt.COPY_FORMAT
            +TOPIC+topic.trim();
    }
    static String answerError(String answer){
        String error=AiAnswerLink.answerError(answer);if(error!=null)return error;
        if(answer.trim().startsWith(HEADER)&&answer.contains(TOPIC)&&answer.contains("Jangan mereka-reka lafaz"))return "Ini arahan carian, bukan jawapan. Salin hasil daripada ChatGPT.";
        return null;
    }
}
