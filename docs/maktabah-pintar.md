# Maktabah Pintar (fasa percubaan)

* Data kitab disimpan dalam SQLite persendirian Android, `maktabah_pintar.db`. Tidak bergantung pada internet untuk carian.
* Buka melalui Maktabah → tambah → Maktabah Pintar, atau Menu DinNote.
* Muat contoh secara pilihan. Fathul Mu'in **belum lengkap**. Contoh berisi tiga petikan dengan halaman digital Syamilah sebenar: [40](https://shamela.ws/book/11327/10), [157](https://shamela.ws/book/11327/130), [598](https://shamela.ws/book/11327/595). Jilid dan edisi cetakan tidak diandaikan.
* Import JSON UTF-8 dengan format `DinNote-Kitab-v1`; fail maksimum 32 MiB, maksimum 500 kitab per fail, 30,000 rekod halaman per kitab dan 100,000 aksara per halaman. ID kitab unik ASCII; satu rekod per jilid/halaman. ID yang sudah wujud ditolak dan import dibatalkan sepenuhnya jika mana-mana rekod tidak sah.
* Carian menggunakan perkataan ternormalisasi (baris Arab dan tatweel diabaikan), semua perkataan mesti sepadan, maksimum 12 perkataan dan 80 hasil. Ini carian teks biasa, bukan AI atau carian semantik.
* Salin dan MyNote mengekalkan rujukan. Pilih Simpan sumber & Syarah AI jika mahu menyimpan satu salinan sumber dalam Maktabah biasa untuk memautkan jawapan AI sedia ada. ChatGPT tetap memerlukan internet dan tidak melakukan carian terus dalam SQLite.
* Eksport JSON berasingan daripada backup nota biasa. Simpan juga fail import asal. Eksport koleksi melebihi 32 MiB belum disokong.
* Label edisi dan halaman adalah metadata pembekal; import tidak mengesahkan kesahihan rujukan. Gunakan sumber berizin atau domain awam.

## Contoh format (petikan sebenar)
```json
{
  "format": "DinNote-Kitab-v1",
  "books": [
    {
      "id": "fath-al-muin-pilot-11327",
      "title": "فتح المعين · Fathul Mu‘in (Petikan Percubaan)",
      "author": "زين الدين المعبري",
      "edition": "Naskhah digital Syamilah 11327 · edisi cetakan belum disahkan",
      "pages": [
        {
          "volume": "",
          "page": "40",
          "text": "الشرط ما يتوقف عليه صحة الصلاة وليس منها وقدمت الشروط على الأركان لأنها أولى بالتقديم إذ الشرط ما يجب تقديمه على الصلاة واستمراره فيها.\nشروط الصلاة خمسة:\nأحدها: طهارة عن حدث وجنابة الطهارة: لغة النظافة والخلوص من الدنس وشرعا: رفع المنع المترتب على الحدث أو النجس.\nفالأولى: أي الطهارة عن الحدث: الوضوء هو بضم الواو استعمال الماء في أعضاء مخصوصة مفتتحا بنية.",
          "url": "https://shamela.ws/book/11327/10"
        }
      ]
    }
  ]
}
```

## Syarah AI Hibrid

Pilihan sumber lalai buat masa ini ialah Online sahaja. Untuk mengaktifkan carian SQLite, pilih Offline + Online atau Kitab tempatan sahaja secara manual. DinNote membuat padanan kata kunci Arab/Rumi terhadap SQLite setempat, bukan carian semantik. Cadangan automatik memerlukan sekurang-kurangnya dua padanan jika terdapat lebih daripada satu kata kunci. Carian manual memerlukan semua kata kunci sepadan. Maksimum 6 cadangan; 3 yang pertama dipilih secara awal, dan boleh disemak/dinyahpilih sebelum membuka ChatGPT atau menyalin arahan. Setiap petikan tambahan dihadkan sekitar 1,400 aksara; petikan panjang mengekalkan sebahagian teks asal dengan penanda \x5b...\x5d.

Pilihan Kitab tempatan sahaja mengarahkan ChatGPT menggunakan bahan terpilih tanpa carian web, tetapi jawapan masih memerlukan perkhidmatan ChatGPT melalui internet. Pilihan Online sahaja tidak melampirkan petikan SQLite tambahan. Mod Online dan Hibrid meminta semakan web hanya jika kemudahan carian web tersedia di ChatGPT; DinNote sendiri tidak melakukan permintaan web ke Syamilah atau menjamin pengesahan sumber. Tiada perubahan dibuat kepada kitab atau nota asal.
