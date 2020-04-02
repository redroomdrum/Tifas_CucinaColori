/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package cucinacolorigestione;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.print.Book;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import my.metodi.*;

/**
 *
 * @author Paolo
 */
public class print implements Printable{

protected PrinterJob pj;
protected PageFormat pf;
protected Font font;
protected FontMetrics fm;
protected Graphics graphics;


public print(String s, String b, String c){
     pj = PrinterJob.getPrinterJob();
     s_et = s;
     s_barcode = b;
     s_data = c;

    Book book = new Book();

    pf = new PageFormat();

    System.out.println("STAMPA");
    
    Paper pap = new Paper();
    pap.setSize(5*72/2.54,10*72/2.54); //la pagina è in 72esimi di pollice
    pap.setImageableArea(0,0,pap.getWidth(),pap.getHeight()); 
    pf.setPaper(pap);

    pf.setOrientation(PageFormat.PORTRAIT); // se la vuoi girata = LANDSCAPE

    book.append(this, pf, 1);

    pj.setPageable(book);   

    if (pj.printDialog())
    try
    {
        pj.print();
        // pj print fare metodo di passagio dati in un vector di pez...
        
    }
    catch (PrinterException e){ 
        System.out.println("ERRORI DI STAMPA: " + e.getMessage());
    }
}
    
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        this.graphics = graphics;
        
        Font font = new Font("Helvetica", Font.PLAIN, 8);
        graphics.setFont(font);
        
        Metodi met = new Metodi();
        //graphics.drawString("data ora: " + met.getTimestampNow("all"), 15, 35);
        graphics.drawString("data ora: " + s_data , 15, 35);
        graphics.drawString("id ricetta: " + s_barcode, 15, 25);
        
        // graphics.drawRect(15, 25, 125, 250);
        int i_riga = 9;
        
        for (int i = 0; i < s_et.split("///").length; i++){
            System.out.println(s_et.split("///")[i]);
            String s_temp = s_et.split("///")[i];
            graphics.drawString(s_temp, 10, 45 + (i*i_riga));
        }
        
        if (pageIndex!=1) return Printable.PAGE_EXISTS;
        else return Printable.NO_SUCH_PAGE;
    }
    
    String s_et = "";
    String s_barcode = "";
    String s_data = "";
    
   public static void main(String[] args) {
        
    }
}           


