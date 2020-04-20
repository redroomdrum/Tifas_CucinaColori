package schede;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Vector;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class MSDS_Sing 
{
    private static MSDS_Sing instance = null;
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private ArrayList<ProdottoScheda> al_schede_prod = new ArrayList<>();
    
    private MSDS_Sing()
    {
	getDatiSchede();
    }
    
    public static MSDS_Sing getInstance(boolean reload)
    {
	if (instance == null || reload)
	    instance = new MSDS_Sing();
	
	return instance;
    }
    
    private void getDatiSchede()
    {
	al_schede_prod = new ArrayList<>();
	
	String s_path_sched_sic = "\\\\TIFAS-NAS-1\\Schede\\SCHEDE DI SICUREZZA\\";
	String s_path_sched_tec = "\\\\TIFAS-NAS-1\\Schede\\SCHEDE TECNICHE\\";
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT ap.codice, ap.nome, f.nome, ap.tipo, ap2f.msds_versione, ap2f.msds_data "
		    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.uso = 't' "
		    + "AND ap.codice != 'temp' "
		    + "AND (ap.classe != 'base' OR ap.classe IS NULL) "
		    + "AND ap.nome NOT LIKE '%ALLUME%'"
		    + "ORDER BY ap.codice";
	    System.out.println(sql_select);
	    Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    for (Hashtable<String, String> ht : v_res)
	    {
		ProdottoScheda ps = new ProdottoScheda();
		
		ps.setCodice(ht.get("ap.codice"));
		ps.setNome(ht.get("ap.nome"));
		ps.setFornitore(ht.get("f.nome"));
		ps.setTipo(ht.get("ap.tipo"));
		
		String msds_versione = ht.get("ap2.fmsds_versione");
		String msds_data = ht.get("ap2f.msds_data");
		
		if (msds_versione != null)
		{
		    ps.setVersione(msds_versione);
		    ps.setData(msds_data, "yyyy-MM-dd");
		}
		
		if (!ps.getTipo().equals("colorante") && !ps.getTipo().equals("manutenzione"))
		    ps.setTecnica(isSchedaPresente(ps.getFornitore(), ps.getNome(), s_path_sched_tec));
		
		ps.setSicurezza(isSchedaPresente(ps.getFornitore(), ps.getNome(), s_path_sched_sic));
		
		al_schede_prod.add(ps);
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private boolean isSchedaPresente(String fornitore, String nome, String s_path)
    {
	File f = new File(s_path + fornitore + "\\" + nome + ".pdf");
	
	return f.exists();
    }  
    
    public ArrayList<ProdottoScheda> getSchede()
    {
	return al_schede_prod;
    }
}