package cucinacolorigestione;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.Barcode39;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.TreeMap;
import java.util.Vector;
import my.metodi.*;

public class CreatePDFEtichettaS  {
    
    public static void main(String args[]){
        TreeMap<String, String> tm_colorante = new TreeMap<>();
        tm_colorante.put("codice", "402030");
                tm_colorante.put("nome", "NERO DISCOLOR frt 56");
                tm_colorante.put("fornitore", "GOOGLE COLOUR");
                tm_colorante.put("classe", "REATTIVI");
                tm_colorante.put("lotto", "5849035789340GN");
                tm_colorante.put("barcode", "12345");
        CreatePDFEtichettaS c = new CreatePDFEtichettaS(tm_colorante);
        
        PrintEtichetta p = new PrintEtichetta();
        p.run();
    }
    
    public String run(ArrayList<String> al)
    {
        System.out.println("barcode _" +  al.get(0));
        String s_barcode = al.get(0);
        String s_codice = al.get(1);
        String s_nome = al.get(2);
        String s_fornitore = al.get(3);
        String s_classe = al.get(4);
        String s_lotto = al.get(5);
        String s_data = al.get(6);
        String s_prev = "Prelevato da: ";
       // ht_supporto = supporto;
        // font
        BaseFont bf_norm = null;
        BaseFont bf_bold = null;
        
        // conf.ini
        
        File f_dir = new File("etichette");
        
        if (!f_dir.exists())
            f_dir.mkdir();
        
        String s = "" + d.getTime();
        
        s_pathFileEtichetta = met.getSaveFolder("etichette", "CucinaColoriGestione") +  
                "\\" + s_codice + "_" + s + ".pdf";
        
        try {
            bf_bold= BaseFont.createFont(
                    BaseFont.HELVETICA_BOLD, "Cp1252", false);
            
            bf_norm = BaseFont.createFont(
                    BaseFont.HELVETICA, "Cp1252", false);
        } catch (DocumentException ex) {
            
        } catch (IOException ex) {
        
        }
         
        try{
            double d_1 = 10.1/0.035;
            int i_1 = met.approssimaIntero(d_1,1);
                   
            double d_2 = 5.3 / 0.035;
            int i_2 = met.approssimaIntero(d_2, 1);

            Rectangle pagesize = new Rectangle(i_1, i_2);

            Document d = new Document(pagesize);

            PdfWriter writer = PdfWriter.getInstance(d,
                    new FileOutputStream(s_pathFileEtichetta));
            d.open();
            PdfContentByte cb = writer.getDirectContent();
            cb.beginText();

            int i_start_v = 135;
            int i_pos_line_v = i_start_v;
            int i_pos_line_o_1 = 20;
            int i_pos_line_o_2 = 60;
            int i_space_v_g = 18;
                    
            int i_dim_font_titoletto = 6;
            int i_dim_font_valore = 10;
            
            // codice
            cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    "CODICE:",
                    i_pos_line_o_1, i_pos_line_v, 0);
            cb.setFontAndSize(bf_norm, i_dim_font_valore);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    s_codice.toUpperCase(),
                    i_pos_line_o_2, i_pos_line_v, 0);

            i_pos_line_v = i_pos_line_v - i_space_v_g;

            // nome
            cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    "NOME:",
                    i_pos_line_o_1, i_pos_line_v, 0);
            
            cb.setFontAndSize(bf_norm, i_dim_font_valore);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    s_nome.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);

            i_pos_line_v = i_pos_line_v - i_space_v_g;

            // fornitore
            cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    "FORNITORE:", i_pos_line_o_1, i_pos_line_v, 0);
            cb.setFontAndSize(bf_norm, i_dim_font_valore);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    s_fornitore.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);

            i_pos_line_v = i_pos_line_v - i_space_v_g;

            // classe
            cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    "CLASSE:", i_pos_line_o_1, i_pos_line_v, 0);
            cb.setFontAndSize(bf_norm, i_dim_font_valore);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    s_classe.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);

            i_pos_line_v = i_pos_line_v - i_space_v_g;

            // lotto
            cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    "LOTTO:", i_pos_line_o_1, i_pos_line_v, 0);

            cb.setFontAndSize(bf_norm, i_dim_font_valore);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    s_lotto.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);

            i_pos_line_v = i_pos_line_v - i_space_v_g;

            // data
            cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    "DATA:", i_pos_line_o_1, i_pos_line_v, 0);
            cb.setFontAndSize(bf_norm, i_dim_font_valore);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    s_data.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);

            i_pos_line_v = i_pos_line_v - i_space_v_g;

            // prelevato da
            cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
            cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
                    s_prev.toUpperCase(), i_pos_line_o_1, i_pos_line_v, 0);

            i_pos_line_v = i_pos_line_v - i_space_v_g;

            // CODE 39
            if (!s_barcode.equals("")) {
                String s_barcode39 = s_barcode;

                Barcode39 code39 = new Barcode39();
                code39.setCode(s_barcode39);
                Image img_barcode = (code39.createImageWithBarcode(cb, null, null));

                img_barcode.getWidth();
                img_barcode.setAbsolutePosition(215, 20);
                img_barcode.setRotationDegrees(90.0f);
                cb.addImage(img_barcode);
            }

            File f = new File(s_pathFileEtichetta + s_barcode + ".pdf");
            cb.stroke();
            cb.endText();

            d.close();
            
        }catch(FileNotFoundException e){
            System.err.println("-" + e.getMessage());
        }
        catch (com.itextpdf.text.DocumentException e){
            System.err.println("-" + e.getMessage());
        }
        
        return s_pathFileEtichetta;
    }
    
    public String getPathEtichetta(){
        return s_pathFileEtichetta;
    }
        
    public CreatePDFEtichettaS(TreeMap<String, String> tm) {
        ArrayList<String> al = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        al.add(tm.getOrDefault("barcode", ""));
        al.add(tm.get("codice"));
        al.add(tm.get("nome"));
        al.add(tm.get("fornitore"));
        al.add(tm.get("classe"));
        al.add(tm.get("lotto"));
        al.add(sdf.format(d));
        
        run(al);
    }
    
    Date d = new Date();
    Metodi met = new Metodi();
   
    MetodiAS metAS = new MetodiAS();
    private String s_pathFileEtichetta = "";
}