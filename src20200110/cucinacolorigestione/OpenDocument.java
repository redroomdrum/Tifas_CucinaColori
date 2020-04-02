/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cucinacolorigestione;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;

/**
 *
 * @author p.buzzi
 */
public class OpenDocument {
    public OpenDocument(File f){
        String s_os =System.getProperty("os.name");
        if (s_os.toUpperCase().contains("WINDOWS") == true){
            if (Desktop.isDesktopSupported()) { 
                try { 
                    Desktop.getDesktop().open(f);  
                } 
                catch (IOException ex) {
                    System.err.println(ex.getMessage());
                } 
            }
            else{
                JOptionPane.showMessageDialog(null,
                "Non è presente un programma predefinito per aprire i file pdf.",
                "Attenzione",
                JOptionPane.WARNING_MESSAGE);
            }
        }
        else if (s_os.toUpperCase().contains("LINUX") == true){
            try {
                if (f.getName().contains(".pdf") == true){
                    Runtime.getRuntime().exec(new String[]{ 
                  "/usr/bin/evince", f.getAbsolutePath() });
                }
                else{
                    JOptionPane.showMessageDialog(null,
                        "Non è associato nessun programma per aprire questo tipo di file.",
                        "Attenzione",
                        JOptionPane.WARNING_MESSAGE);
                }
            } catch (IOException ex) {
            }
        } 
        
    }   
}
