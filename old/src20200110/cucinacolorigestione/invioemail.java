/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package cucinacolorigestione;

/**
 *
 * @author Paolo
 */

import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;
import javax.mail.*;
import javax.mail.internet.*;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;



public class invioemail {

    private static final String SMTP_HOST_NAME = "smtp.gmail.com";
    private static final int SMTP_HOST_PORT = 587;
    private static final String SMTP_AUTH_USER = "tifas.auto@gmail.com";
    private static final String SMTP_AUTH_PWD  = "YEiQPVENYSP";
    
    public  invioemail(Vector col, Hashtable mail, int id, String note) throws MessagingException {
        
        i_id = id;
        v_col = col;
        ht_mail = mail;
        s_note = note;
        
        
        JPanel panel = new JPanel();
        JLabel label = new JLabel("Inserisci la password");
        JPasswordField pass = new JPasswordField(10);
        panel.add(label);
        panel.add(pass);
        String[] options = new String[]{"Annulla", "Conferma"};
        int option = JOptionPane.showOptionDialog(null, panel, "Password",
                                 JOptionPane.NO_OPTION, JOptionPane.PLAIN_MESSAGE,
                                 null, options, options[1]);
        
        if(option == 1) 
        {
            String s_OK = "arancione";
            String s_OK1 = "ARANCIONE";
            String s_pass = new String (pass.getPassword());
            
             System.out.println(s_pass);
             System.out.println(s_OK);
             
            if (s_OK.equals(s_pass) == true |
                    s_OK1.equals(s_pass)){
                System.out.println("Password OK");
                b_ok = true;
                invio();
            }
            else{
                //custom title, warning icon
                JOptionPane.showMessageDialog(null,
                    "La password inserita è sbagliata",
                    "Attenzione",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    public boolean mailInviata(){
        return b_ok;
    }

    public void invio() throws MessagingException {
        Properties props = new Properties();
        
        if (((String)ht_mail.get("email")).equals("") == true |
                ht_mail.get("email") == null){
        }
        else{
            
                System.out.println("INVIO MAIL");

                props.put("mail.transport.protocol", "smtps");
                props.put("mail.smtps.host", SMTP_HOST_NAME);
                props.put("mail.smtps.auth", "true");
                // props.put("mail.smtps.quitwait", "false");

                Session mailSession = Session.getDefaultInstance(props);
                mailSession.setDebug(true);
                Transport transport = mailSession.getTransport();

                MimeMessage message = new MimeMessage(mailSession);

                String s_testo_1 = 
                        "<p> alla cortese attenzione dell'ufficio vendite.\n" +
                        "vogliate inviarci i seguenti prodotti:<br><br>";

                for (int i = 0; i < v_col.size(); i++){
                    s_testo_1 = s_testo_1 + "<b> - " + v_col.get(i) + "</b><br>";
                }

                if (s_note.equals("") == false){
                    s_testo_1 = s_testo_1 + "<br>" + s_note + "<br>";
                }

                /*
                s_testo_1 = s_testo_1 + "\nDetti prodotti devono essere conformi alle seguenti normative: OEKO-TEX, C.T.W., M.R.S.L., GB CINA, "
                        + "in caso contrario vi preghiamo di informarci tempestivamente.\n\n";

                s_testo_1 = s_testo_1 + "La consegna dovra' essere effettuata entro 5 giorni lavorativi, in caso il prodotto non fosse disponibile per la totalita' dell'ordine "
                        + " vi preghiamo di segnalarcelo per tempo.\n\n";
                
                s_testo_1 = s_testo_1 + "Questa mail è stata generata automaticamente da un indirizzo di posta elettronica 'No Reply', non è quindi possibile rispondere a questa e-mail direttamente, "
                        + " per qualsiasi richiesta utilizzare gentilmente l'indirizzo: jet@tifas.it.\n\n";
                
                */
                
                s_testo_1 += "</p><br/>";
                s_testo_1 += "<b>CONDIZIONI DI FORNITURA – CONFORMITA’ DEI PRODOTTI</b><br/>";
                s_testo_1 += "<p>Con la consegna dei prodotti oggetto del presente ordine, confermate che gli stessi "
			+ "non contengono intenzionalmente le sostanze elencate nella MRSL ZDHC Version 1.1 2015 "
			+ "(<a href=\"http://www.roadmaptozero.com/fileadmin/pdf/MRSL_v1_1.pdf\">"
			+ "http://www.roadmaptozero.com/fileadmin/pdf/MRSL_v1_1.pdf</a>).<br/><br/>"
			+ "Confermate inoltre che ove le stesse siano presenti come impurezze esse "
			+ "sono al di sotto dei seguenti limiti:"
			+ "<ul>"
			    + "<li>"
				+ "<b>PFC (short and long chains) < 2 mg/kg,</b> come richiesto dal marchio Burberry;"
			    + "</li>"
			    + "<li>"
				+ "<b>Clorofenoli < 10 mg/kg,</b> come da nostra specifica richiesta in deroga alla MRSL di ZDHC;"
			    + "</li>"
			    + "<li>"
				+ "<b>APEO <50 mg/kg,</b> come da nostra specifica richiesta in deroga alla MRSL di ZDHC;"
			    + "</li>"
			    + "<li>"
				+ "<b>Sostanze aggiuntive,</b> come richiesto dalla MRSL marchio Kering;"
			    + "</li>"
			+ "</ul>"
			+ "In adempimento alle richieste del marchio Inditex, i prodotti ricevuti devono rispettare i requisiti del "
			+ "documento RTM (acronimo di Ready to Manufacturing) e saranno accompagnati, se pertinenti, dalle "
			+ "evidenze di adempimento al punto 10.3. Confermate inoltre che le condizioni applicative riportate "
			+ "nelle Schede Tecniche, consentono di rispettare i limiti previsti sull’articolo finito dal documento CTW "
			+ "(acronimo di Clear to Wear).<br/><br/>"
			+ "In caso di prodotti presenti nella The List, siete pregati di informarci immediatamente nel caso in cui "
			+ "l’ordine contenga prodotti classificati come C (non conformi al CTW).<br/><br/>"
			+ "Rispettano, inoltre, i requisiti del Regolamento Reach in particolare agli allegati XIV, XV, XVII in merito "
			+ "al contenuto di sostanze ristrette; qualsiasi sostanza indicata nella lista SVHC, aggiornata a Giugno 2019, è al di sotto "
			+ "dello 0.1% in peso.<br/>"
			+ "Nel caso in cui abbiate evidenze della non conformità (palese o sospetta) della merce ai requisiti "
			+ "richiesti siete pregati di scrivere a "
			+ "<a href=\"mailto:tifasspa@virgilio.it\">tifasspa@virgilio.it</a>, "
			+ "<a href=\"mailto:c.roselli@tifas.it\">c.roselli@tifas.it</a>, "
			+ "<a href=\"mailto:e.scudella@elleacitilab.com\">e.scudella@elleaciti.com</a><br/>"
			+ "</p><br/>"
			+ "<b>CONDIZIONI DI FORNITURA – CODIFICA E NUMERO DEI LOTTI</b><br/>"
			+ "<p>"
			+ "Al fine di garantire la tracciabilità e di razionalizzare gli acquisti, siete pregati, ove possibile, di "
			+ "consegnare un unico lotto per fornitura accompagnato dal numero di lotto del Vostro fornitore se si tratta di una rivendita.<br/>"
			+ "Se vi fosse possibile consegnare lo stesso lotto della consegna precedente (fermo restando che tale "
			+ "lotto sia prodotto con stessi lotti di materia prima dello stesso fornitore), o un numero diverso ma corrispondente "
			+ "allo stesso lotto dei vostri fornitori, siete pregati di indicarcelo nei documenti di trasporto o in documentazione allegata.<br/><br/>"
			+ "<b>La spedizione dell’ordine sopra riportato implica che avete compreso e accettato le condizioni "
			+ "sopra riportate.</b><br/>"
			+ "</p>";
                
                s_testo_1 = s_testo_1 + "<p>Questa e-mail è stata generata automaticamente ed inviata da un indirizzo di posta elettronica 'No Reply', <br>"
                        + " non è quindi possibile rispondere direttamente, per qualsiasi richiesta non relativa alla conformità del prodotto <br>"
                        + " utilizzare gentilmente l'indirizzo: <a href=\"mailto:c.roselli@tifas.it\">c.roselli@tifas.it</a></p> ";
                
                s_testo_1 = s_testo_1 + "<p>Ringraziandovi anticipatamente per la vostra cortese collaborazione, porgiamo i nostri più cordiali saluti<br><br>";

                s_testo_1 = s_testo_1 + "Claudio Roselli<br>x Ti.F.A.S. spa</p>";

                
                
                String s_mail = (String)ht_mail.get("email");
                
                // TODO: deconmentare
                if (s_mail.contains(",") == true){
                    String[] sa = s_mail.split(",");
                    for (int i = 0; i < sa.length; i++) {
                        message.addRecipient(Message.RecipientType.TO,
                         new InternetAddress(sa[i]));
                    }
                }
                else{
                    message.addRecipient(Message.RecipientType.TO,
                         new InternetAddress(s_mail));
                }
                
                String s_oggetto = "ordine numero: " + i_id;
                
                if (s_mail.contains("zaitex") == true){
                    s_oggetto = s_oggetto + " - magazzino Villaguardia";
                }
                message.setSubject(s_oggetto);
                
                message.setContent(s_testo_1, "text/html; charset=utf-8");
                     
                System.out.println(s_testo_1);
               
                message.addRecipient(Message.RecipientType.CC,
                     new InternetAddress("paolo@tifas.it"));                       
                message.addRecipient(Message.RecipientType.CC,
                     new InternetAddress("c.roselli@tifas.it"));
                message.addRecipient(Message.RecipientType.CC,
                     new InternetAddress("g.madeo@tifas.it"));
                message.addRecipient(Message.RecipientType.CC,
                     new InternetAddress("tifas@tifas.it"));
                
                transport.connect
                  (SMTP_HOST_NAME, SMTP_HOST_PORT, SMTP_AUTH_USER, SMTP_AUTH_PWD);

                transport.sendMessage(message,
                    message.getRecipients(Message.RecipientType.TO));
                                
                transport.sendMessage(message, 
                        message.getRecipients(Message.RecipientType.CC));
                
                transport.close();
              
                JOptionPane.showMessageDialog(null,
                    "Ordine inviato correttamente.\n"
                            + "Controllare la posta in arrivo."
                            + "\nGrazie.");
        }
    }
    
    String s_note;
    Vector v_col;
    Hashtable ht_mail;
    int i_id;
    private boolean b_ok = false;
}