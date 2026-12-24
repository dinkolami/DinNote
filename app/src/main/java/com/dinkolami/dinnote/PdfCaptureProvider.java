package com.dinkolami.dinnote;
public class PdfCaptureProvider extends android.content.ContentProvider {
 public boolean onCreate(){return true;}
 private java.io.File file(android.net.Uri uri){
  String name=uri.getLastPathSegment();
  if(uri.getPathSegments().size()!=1||name==null||!name.matches("capture_[0-9a-f-]+\\.png"))throw new SecurityException("Invalid capture");
  return new java.io.File(new java.io.File(getContext().getCacheDir(),"pdf_capture"),name);
 }
 public String getType(android.net.Uri uri){return "image/png";}
 public android.os.ParcelFileDescriptor openFile(android.net.Uri uri,String mode)throws java.io.FileNotFoundException{
  if(!"r".equals(mode))throw new SecurityException("Read only");
  return android.os.ParcelFileDescriptor.open(file(uri),android.os.ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public android.database.Cursor query(android.net.Uri uri,String[] projection,String selection,String[] args,String sort){
  java.io.File f=file(uri);String[] cols=projection==null?new String[]{"_display_name","_size"}:projection;
  android.database.MatrixCursor cursor=new android.database.MatrixCursor(cols);Object[] row=new Object[cols.length];
  for(int i=0;i<cols.length;i++){if("_display_name".equals(cols[i]))row[i]=f.getName();else if("_size".equals(cols[i]))row[i]=f.length();}
  if(f.isFile())cursor.addRow(row);return cursor;
 }
 public android.net.Uri insert(android.net.Uri u,android.content.ContentValues v){throw new UnsupportedOperationException();}
 public int update(android.net.Uri u,android.content.ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
 public int delete(android.net.Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
