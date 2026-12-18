package com.dinkolami.dinnote;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

/** Independent offline database. Data is never written into the APK or the posting preferences. */
final class SmartMaktabahStore extends SQLiteOpenHelper {
    static final String FORMAT="DinNote-Kitab-v1";
    static final int LIMIT=80;
    static final String SAMPLE_ID="fath-al-muin-pilot-11327";
    static final String SAMPLE="{\"format\":\"DinNote-Kitab-v1\",\"books\":[{\"id\":\"fath-al-muin-pilot-11327\",\"title\":\"فتح المعين · Fathul Mu‘in (Petikan Percubaan)\",\"author\":\"زين الدين المعبري\",\"edition\":\"Naskhah digital Syamilah 11327 · edisi cetakan belum disahkan\",\"pages\":[{\"volume\":\"\",\"page\":\"40\",\"text\":\"الشرط ما يتوقف عليه صحة الصلاة وليس منها وقدمت الشروط على الأركان لأنها أولى بالتقديم إذ الشرط ما يجب تقديمه على الصلاة واستمراره فيها.\\nشروط الصلاة خمسة:\\nأحدها: طهارة عن حدث وجنابة الطهارة: لغة النظافة والخلوص من الدنس وشرعا: رفع المنع المترتب على الحدث أو النجس.\\nفالأولى: أي الطهارة عن الحدث: الوضوء هو بضم الواو استعمال الماء في أعضاء مخصوصة مفتتحا بنية.\",\"url\":\"https://shamela.ws/book/11327/10\"},{\"volume\":\"\",\"page\":\"157\",\"text\":\"وتسن الصلاة على النبي صلى الله عليه وسلم قبل الإقامة على ما قاله النووي في شرح الوسيط واعتمده شيخنا ابن زياد وقال: أما قبل الأذان فلم أر في ذلك شيئا.\\nوقال الشيخ الكبير البكري أنها تسن قبلهما ولا يسن محمد رسول الله بعدهما.\",\"url\":\"https://shamela.ws/book/11327/130\"},{\"volume\":\"\",\"page\":\"598\",\"text\":\"ويسن القيام لمن فيه فضيلة ظاهرة من نحو صلاح أو علم أو ولادة أو ولاية مصحوبة بصيانة.\\nقال ابن عبد السلام أو لمن يرجى خيره أو يخشى شره ولو كافرا خشي منه ضررا عظيما.\\nويحرم على الرجل أن يحب قيامهم له.\\nويسن تقبيل قادم من سفر ومعانقته للاتباع.\",\"url\":\"https://shamela.ws/book/11327/595\"}]}]}";
    SmartMaktabahStore(Context c){super(c.getApplicationContext(),"maktabah_pintar.db",null,1);}
    @Override public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE books(id TEXT PRIMARY KEY,title TEXT NOT NULL,author TEXT NOT NULL,edition TEXT NOT NULL)");
        db.execSQL("CREATE TABLE pages(_id INTEGER PRIMARY KEY,book_id TEXT NOT NULL,volume TEXT NOT NULL,page TEXT NOT NULL,body TEXT NOT NULL,url TEXT NOT NULL,search TEXT NOT NULL,UNIQUE(book_id,volume,page),FOREIGN KEY(book_id) REFERENCES books(id))");
        db.execSQL("CREATE INDEX pages_book ON pages(book_id)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion){throw new IllegalStateException("Versi pangkalan data tidak disokong");}
    boolean hasBook(String id){try(Cursor c=getReadableDatabase().rawQuery("SELECT 1 FROM books WHERE id=?",new String[]{id})){return c.moveToFirst();}}
    int[] counts(){try(Cursor c=getReadableDatabase().rawQuery("SELECT (SELECT count(*) FROM books),(SELECT count(*) FROM pages)",null)){return c.moveToFirst()?new int[]{c.getInt(0),c.getInt(1)}:new int[]{0,0};}}
    private static String required(JSONObject o,String field,int max)throws Exception{
        String value=o.getString(field).trim();if(value.isEmpty()||value.length()>max)throw new IllegalArgumentException("Medan tidak sah: "+field);return value;
    }
    private static String optional(JSONObject o,String field,int max)throws Exception{
        String value=o.optString(field,"").trim();if(value.length()>max)throw new IllegalArgumentException("Medan terlalu panjang: "+field);return value;
    }
    int importJson(String json)throws Exception{
        JSONObject packageData=new JSONObject(json);
        if(!FORMAT.equals(packageData.optString("format")))throw new IllegalArgumentException("Format mestilah "+FORMAT);
        JSONArray books=packageData.getJSONArray("books");if(books.length()==0||books.length()>500)throw new IllegalArgumentException("Tiada kitab atau terlalu banyak kitab");
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();int count=0;
        try{
            for(int i=0;i<books.length();i++){
                JSONObject book=books.getJSONObject(i);String id=required(book,"id",160),title=required(book,"title",300),author=optional(book,"author",300),edition=optional(book,"edition",600);
                if(!id.matches("[A-Za-z0-9._-]{1,160}"))throw new IllegalArgumentException("ID kitab tidak sah");
                if(hasBook(id))throw new IllegalArgumentException("Kitab sudah ada: "+title+" (ID "+id+")");
                JSONArray pages=book.getJSONArray("pages");if(pages.length()==0||pages.length()>30000)throw new IllegalArgumentException("Bilangan halaman tidak sah");
                ContentValues b=new ContentValues();b.put("id",id);b.put("title",title);b.put("author",author);b.put("edition",edition);db.insertOrThrow("books",null,b);
                for(int j=0;j<pages.length();j++){
                    JSONObject p=pages.getJSONObject(j);String volume=optional(p,"volume",40),page=required(p,"page",80),body=p.getString("text"),url=optional(p,"url",1000);
                    if(body.trim().isEmpty()||body.length()>100000)throw new IllegalArgumentException("Teks halaman tidak sah: "+page);
                    if(!url.isEmpty()&&!url.startsWith("https://"))throw new IllegalArgumentException("Pautan sumber hendaklah HTTPS");
                    ContentValues row=new ContentValues();row.put("book_id",id);row.put("volume",volume);row.put("page",page);row.put("body",body);row.put("url",url);
                    row.put("search",AiAnswerIndex.normalize(title+" "+author+" "+volume+" "+page+" "+body));db.insertOrThrow("pages",null,row);count++;
                }
            }
            db.setTransactionSuccessful();return count;
        }finally{db.endTransaction();}
    }
    static final class Page{
        final String bookId,title,author,edition,volume,page,body,url;
        Page(Cursor c){bookId=c.getString(0);title=c.getString(1);author=c.getString(2);edition=c.getString(3);volume=c.getString(4);page=c.getString(5);body=c.getString(6);url=c.getString(7);}
        String location(){return (volume.isEmpty()?"":"Jilid "+volume+" · ")+"Hlm. "+page;}
        String reference(){return title+" · "+location()+(author.isEmpty()?"":"\n"+author)+(edition.isEmpty()?"":"\n"+edition)+(url.isEmpty()?"":"\n"+url);}
        String citationText(){return body+"\n\nSumber: "+reference();}
    }
    ArrayList<Page> search(String query){
        String[] terms=AiAnswerIndex.terms(query);if(terms.length>12)throw new IllegalArgumentException("Gunakan maksimum 12 perkataan");
        String sql="SELECT b.id,b.title,b.author,b.edition,p.volume,p.page,p.body,p.url FROM pages p JOIN books b ON b.id=p.book_id";
        StringBuilder where=new StringBuilder();for(int i=0;i<terms.length;i++)where.append(i==0?" WHERE ":" AND ").append("instr(p.search,?)>0");
        ArrayList<Page> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery(sql+where+" ORDER BY b.title,p._id LIMIT "+LIMIT,terms)){while(c.moveToNext())out.add(new Page(c));}return out;
    }

    /** Ranked keyword matches across imported books; no external access. */
    ArrayList<Page> related(String[] terms,boolean exact){
        ArrayList<Page> out=new ArrayList<>();
        if(terms.length==0)return out;
        if(terms.length>AiHybridPrompt.MAX_TERMS)throw new IllegalArgumentException("Terlalu banyak kata kunci");
        StringBuilder score=new StringBuilder();
        for(int i=0;i<terms.length;i++){
            if(i>0)score.append("+");
            score.append("CASE WHEN instr(p.search,?)>0 THEN 1 ELSE 0 END");
        }
        String sql="SELECT * FROM (SELECT b.id,b.title,b.author,b.edition,p.volume,p.page,p.body,p.url,("+score+") AS hits,p._id AS order_id FROM pages p JOIN books b ON b.id=p.book_id) WHERE hits>="+(exact?terms.length:Math.min(2,terms.length))+" ORDER BY hits DESC, title, order_id LIMIT "+AiHybridPrompt.MAX_RESULTS;
        try(Cursor c=getReadableDatabase().rawQuery(sql,terms)){while(c.moveToNext())out.add(new Page(c));}
        return out;
    }

    String exportJson()throws Exception{
        JSONObject result=new JSONObject();result.put("format",FORMAT);JSONArray books=new JSONArray();result.put("books",books);SQLiteDatabase db=getReadableDatabase();
        try(Cursor b=db.rawQuery("SELECT id,title,author,edition FROM books ORDER BY title",null)){while(b.moveToNext()){
            JSONObject item=new JSONObject();item.put("id",b.getString(0));item.put("title",b.getString(1));item.put("author",b.getString(2));item.put("edition",b.getString(3));JSONArray pages=new JSONArray();item.put("pages",pages);
            try(Cursor p=db.rawQuery("SELECT volume,page,body,url FROM pages WHERE book_id=? ORDER BY _id",new String[]{b.getString(0)})){while(p.moveToNext()){JSONObject row=new JSONObject();row.put("volume",p.getString(0));row.put("page",p.getString(1));row.put("text",p.getString(2));row.put("url",p.getString(3));pages.put(row);}}
            books.put(item);
        }}
        return result.toString();
    }
}
