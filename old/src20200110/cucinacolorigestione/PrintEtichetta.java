/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package cucinacolorigestione;

import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.print.PrintService;
import javax.swing.JOptionPane;
import org.apache.pdfbox.pdmodel.*;

public class PrintEtichetta {
    PrintEtichetta(){}
    
    public void setPrinter(String s){
        s_printer = s;
    }
    
    public void setPath(String s){
        s_path = s;
    }
    
    public void run(){
        
        boolean silentPrint = true;
        String printerindx = "1";
        
        System.out.println("path: " + s_path);
         PDDocument document = null;
        try
        {
            try {
                String s_file = "";
                s_file = s_path;
                System.out.println(s_file);
                document = PDDocument.load(s_file);
            } catch (IOException ex) {
                System.err.println(ex.getMessage());
            }

            //TODO : ADD CODE TO SET PAPER SIZE TO A4 AND 
            //ADD CODE TO SET PAGE SCALING TO : NO SCALING

            PrinterJob printJob = PrinterJob.getPrinterJob();

            if(printerindx != null )
            {
                PrintService[] printServices = PrinterJob.lookupPrintServices();
                System.out.println("mia: " + s_printer);
                for(PrintService printService : printServices){
                    System.out.println(printService.getName());
                    if(printService.getName().equals(s_printer) == true){
                        try {
                            printJob.setPrintService(printService);
                            break;
                        } catch (PrinterException ex) {
                            Logger.getLogger(PrintEtichetta.class.getName()).log(Level.SEVERE, null, ex);
                            System.out.println(ex.getMessage());
                        }
                    }
                }
            }

            if( silentPrint ){
                try {
                    document.silentPrint( printJob );
                } catch (java.awt.print.PrinterException ex) {/*
                    Logger.getLogger(Print.class.getName()).log(Level.SEVERE, null, ex);
                    JOptionPane.showMessageDialog(null,
                        "La stampa non è stata completata.",
                        "Attenzione",
                        JOptionPane.WARNING_MESSAGE);*/
                    
                }
            }else{
                try {
                    document.print( printJob );
                } catch (java.awt.print.PrinterException ex) {
                    Logger.getLogger(PrintEtichetta.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        finally{
            if( document != null ){
                try {
                    document.close();
                } catch (IOException ex) {
                    Logger.getLogger(PrintEtichetta.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }     
    }
    
    private String s_printer = "";
    private String s_path = "";
}
