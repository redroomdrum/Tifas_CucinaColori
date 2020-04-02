package nuovo_prodotto;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.TreeMap;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class Singleton 
{
    private static Singleton instance = null;
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private ArrayList<String> al_fornitori = new ArrayList<>();
    private ArrayList<String> al_tipi = new ArrayList<>();
    private ArrayList<String> al_classi = new ArrayList<>();
    private ArrayList<String> al_classi_spec = new ArrayList<>();
    private ArrayList<String> al_classi_chimiche = new ArrayList<>();
    private ArrayList<String> al_stati_fisici = new ArrayList<>();
    private ArrayList<String> al_processi_utilizzo = new ArrayList<>();
    private ArrayList<String> al_funzioni_icea = new ArrayList<>();
    
    private Singleton()
    {
	getDati();
	
	Collections.sort(al_fornitori);
	Collections.sort(al_tipi);
	Collections.sort(al_classi);
	Collections.sort(al_classi_spec);
	Collections.sort(al_classi_chimiche);
	Collections.sort(al_stati_fisici);
	Collections.sort(al_processi_utilizzo);
	Collections.sort(al_funzioni_icea);
    }
    
    public static Singleton getInstance()
    {
	if (instance == null)
	    instance = new Singleton();
	
	return instance;
    }
    
    private void getDati()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_fornitori = "SELECT DISTINCT fornitore "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND fornitore IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    String sql_tipi = "SELECT DISTINCT tipo "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND tipo IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    String sql_classi = "SELECT DISTINCT classe "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND classe IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    String sql_classi_spec = "SELECT DISTINCT classe_spec "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND classe_spec IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    String sql_classi_chimiche = "SELECT DISTINCT class_chimica "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND class_chimica IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    String sql_stati_fisici = "SELECT DISTINCT stato_fisico "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND stato_fisico IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    String sql_processi_utilizzo = "SELECT DISTINCT processo_utilizzo "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND processo_utilizzo IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    String sql_funzioni_icea = "SELECT DISTINCT funzione_icea "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND codice != '1' "
		    + "AND codice != 'temp' "
		    + "AND funzione_icea IS NOT NULL "
		    + "AND fornitore != 'temp'";
	    ArrayList<TreeMap<String, String>> al_res_fornitori = con.getResultAlTm(sql_fornitori);
	    ArrayList<TreeMap<String, String>> al_res_tipo = con.getResultAlTm(sql_tipi);
	    ArrayList<TreeMap<String, String>> al_res_classe = con.getResultAlTm(sql_classi);
	    ArrayList<TreeMap<String, String>> al_res_classe_spec = con.getResultAlTm(sql_classi_spec);
	    ArrayList<TreeMap<String, String>> al_res_classe_chim = con.getResultAlTm(sql_classi_chimiche);
	    ArrayList<TreeMap<String, String>> al_res_stato = con.getResultAlTm(sql_stati_fisici);
	    ArrayList<TreeMap<String, String>> al_res_proc_uso = con.getResultAlTm(sql_processi_utilizzo);
	    ArrayList<TreeMap<String, String>> al_res_icea = con.getResultAlTm(sql_funzioni_icea);
	    
	    con.close();
	    
	    al_fornitori = composeAlFromQuery(al_res_fornitori, "fornitore");
	    al_tipi = composeAlFromQuery(al_res_tipo, "tipo");
	    al_classi = composeAlFromQuery(al_res_classe, "classe");
	    al_classi_spec = composeAlFromQuery(al_res_classe_spec, "classe_spec");
	    al_classi_chimiche = composeAlFromQuery(al_res_classe_chim, "class_chimica");
	    al_stati_fisici = composeAlFromQuery(al_res_stato, "stato_fisico");
	    al_processi_utilizzo = composeAlFromQuery(al_res_proc_uso, "processo_utilizzo");
	    al_funzioni_icea = composeAlFromQuery(al_res_icea, "funzione_icea");
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private ArrayList<String> composeAlFromQuery(ArrayList<TreeMap<String, String>> al_res, String key)
    {
	ArrayList<String> al_out = new ArrayList<>();
	
	for (TreeMap<String, String> tm : al_res)
	{
	    String valore = tm.get(key).trim();
	    
	    if (!al_out.contains(valore))
		al_out.add(valore);
	}
	
	return al_out;
    }

    public ArrayList<String> getListaFornitori()
    {
	return al_fornitori;
    }

    public ArrayList<String> getListaTipi()
    {
	return al_tipi;
    }

    public ArrayList<String> getListaClassi()
    {
	return al_classi;
    }

    public ArrayList<String> getListaClassiSpec()
    {
	return al_classi_spec;
    }

    public ArrayList<String> getListaClassiChimiche()
    {
	return al_classi_chimiche;
    }

    public ArrayList<String> getListaStatiFisici()
    {
	return al_stati_fisici;
    }

    public ArrayList<String> getListaProcessiUtilizzo()
    {
	return al_processi_utilizzo;
    }

    public ArrayList<String> getListaFunzioniICEA()
    {
	return al_funzioni_icea;
    }
    
    public Boolean isProdottoPresente(String codice, String nome)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT codice "
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND (codice = '" + codice + "' OR "
		    + "nome = '" + nome + "')";
	    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
	    
	    con.close();
	    
	    return !al_res.isEmpty();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    return null;
	}
    }
    
    public boolean insertProdotto(TreeMap<String, String> tm_valori)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
	    
	    al_row.add(tm_valori);
	    
	    con.insertAl(al_row, "archivio_prodotti");
	    con.close();
	    
	    return true;
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    return false;
	}
    }
}