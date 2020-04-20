/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package cucinacolorigestione;

import fornitore.FornitoreSing;
import frasi_rischio.FR_Sing;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Vector;
import javax.swing.JOptionPane;
import my.metodi.ConnessionePG;
import my.metodi.MachineConfig;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

/**
 *
 * @author Paolo
 */
public class CucinaColoriGestione {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            // TODO code application logic here
            SwitchDB.getIstance().setDbTifas("tifas");
	    
	    if (SwitchDB.getIstance().getDbTifas().startsWith("test"))
	    {
		String psw = JOptionPane.showInputDialog(null, 
			"Inserisci la password", 
			"Database di test", 
			JOptionPane.QUESTION_MESSAGE);
		
		if (psw == null)
		    return;
		
		if (!psw.equals("bamba"))
		    return;
	    }
	    
            FornitoreSing.getInstance();
            
	    MachineConfig.getInstance(new Metodi().getNomePC().toUpperCase(), SwitchDB.getIstance().getDbTifas(), "CucinaColoriGestione");	    
            FR_Sing sing = FR_Sing.getInstance();
            String dbTifas = SwitchDB.getIstance().getDbTifas();
            ConnessionePG con = new ConnessionePG(dbTifas);
            String sql = "SELECT stato FROM stato_programmi "
                    + " WHERE nome = 'cucina colori'";
            Vector v_par = new Vector();
            v_par.add("stato");
            
            Vector v_res = con.getResult(sql, v_par);
            con.close();
            Hashtable ht = (Hashtable) v_res.get(0);
            ListaProdotti lp = ListaProdotti.getIstance();
            
            if ((boolean)ht.get("stato").equals("t")){
                Main m = new Main();
            }
            else{
                
            JOptionPane.showMessageDialog(null,
                "Atttenzione: Il programma è attualmente in manutenzione.\nCi scusiamo per il disagio",
                "Gestione Cucina Colori",
                JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            
        }
    }
}
