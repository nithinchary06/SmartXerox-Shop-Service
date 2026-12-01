package com.smartxerox.shop.service;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.util.Map;
@Service
public class QrCodeService {
 public byte[] png(String content,int size){
  try{BitMatrix matrix=new MultiFormatWriter().encode(content,BarcodeFormat.QR_CODE,size,size,Map.of(EncodeHintType.MARGIN,1));ByteArrayOutputStream out=new ByteArrayOutputStream();MatrixToImageWriter.writeToStream(matrix,"PNG",out);return out.toByteArray();}
  catch(Exception e){throw new IllegalStateException("QR generation failed",e);}
 }
}