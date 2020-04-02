package sing;

import frasi_rischio.FR_Frasi;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.TreeMap;
import java.util.Vector;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class FR_Sing 
{
    private static FR_Sing instance = null;
    private TreeMap<String, ArrayList<FR_Frasi>> tm_dati = new TreeMap<>();
    private TreeMap<String, ArrayList<FR_Frasi>> tm_lista_frasi = new TreeMap<>();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    
    private FR_Sing() 
    {
	loadListaFrasi();
	loadListaProdotti2Frasi();
    }
    
    public static FR_Sing getInstance()
    {
	if (instance == null)
	    instance = new FR_Sing();
	
	return instance;
    }
    
    private void loadListaProdotti2Frasi()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT p2f.codice_prodotto, p2f.codice_fornitore, "
                    + " pf.codice, pf.tipo, pf.nota, pf.attivo "
		    + "FROM prodotti2frasi p2f, prodotti_frasi pf "
		    + "WHERE p2f.valore = pf.codice "
		    + "ORDER BY p2f.codice_prodotto, pf.codice";
	    System.out.println(sql_select);
            Vector v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    for (int i = 0; i < v_res.size(); i++)
	    {
                Hashtable ht = (Hashtable) v_res.get(i);
		String codice_prodotto = (String) ht.get("p2f.codice_prodotto");
                String codice_fornitore = (String) ht.get("p2f.codice_fornitore");
		String codice_frase = (String) ht.get("pf.codice");
		String tipo_frase = (String) ht.get("pf.tipo");
		String nota_frase = (String) ht.get("pf.nota");
		String attivo_frase = (String) ht.get("pf.attivo");
		FR_Frasi frase = new FR_Frasi();
		
		frase.setCodice(codice_frase);
		frase.setTipo(tipo_frase);
		frase.setNota(nota_frase);
		frase.setAttivo(attivo_frase.equals("t"));
		
		ArrayList<FR_Frasi> al_frasi = tm_dati.getOrDefault(codice_prodotto
                        + "." + codice_fornitore, 
                        new ArrayList<FR_Frasi>());
		
		al_frasi.add(frase);
		
		tm_dati.put(codice_prodotto + "." +
                        codice_fornitore, al_frasi);
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    ex.printStackTrace();
	}
    }
    
    private void loadListaFrasi()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT * "
		    + "FROM prodotti_frasi "
		    + "WHERE attivo = 't' "
		    + "ORDER BY codice";
	    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
	    
	    con.close();
	    
	    for (TreeMap<String, String> tm : al_res)
	    {
		String codice = tm.get("codice");
		String tipo = tm.get("tipo");
		String nota = tm.get("nota");
		boolean attivo = tm.get("attivo").equals("t");
		FR_Frasi frase = new FR_Frasi();
		
		frase.setCodice(codice);
		frase.setTipo(tipo);
		frase.setNota(nota);
		frase.setAttivo(attivo);
		
		ArrayList<FR_Frasi> al_frasi = tm_lista_frasi.getOrDefault(tipo, new ArrayList<FR_Frasi>());
		
		al_frasi.add(frase);
		tm_lista_frasi.put(tipo, al_frasi);
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    ex.printStackTrace();
	}
    }
    
    public ArrayList<FR_Frasi> getListaFrasiByCodici(String codice, String fornitore)
    {
	return tm_dati.getOrDefault(codice + "." + fornitore, new ArrayList<FR_Frasi>());
    }
    
    public ArrayList<FR_Frasi> getListaFrasiByTipo(String tipo)
    {
	return tm_lista_frasi.getOrDefault(tipo, new ArrayList<FR_Frasi>());
    }
    
    public TreeMap<String, ArrayList<FR_Frasi>> getListaFrasi()
    {
	return tm_lista_frasi;
    }
    
    public ArrayList<FR_Frasi> filtraFrasi(ArrayList<FR_Frasi> frasi, String filtro)
    {
	if (filtro == null || filtro.trim().isEmpty())
	    return frasi;
	
	ArrayList<FR_Frasi> al_out = new ArrayList<>();
	
	filtro = filtro.toLowerCase();
	
	for (FR_Frasi frase : frasi)
	{
	    boolean b_ok = true;
	    String[] spl_filtro = filtro.split(" ");
	    
	    for (String s : spl_filtro)
	    {
		s = s.trim();
		
		if (!frase.getCodice().toLowerCase().contains(s) && !frase.getNota().toLowerCase().contains(s))
		{
		    b_ok = false;
		    continue;
		}
	    }
	    
	    if (b_ok)
		al_out.add(cloneClassFrase(frase));
	}
	
	return al_out;
    }
    
    private FR_Frasi cloneClassFrase(FR_Frasi to_clone)
    {
	FR_Frasi out = new FR_Frasi();
	
	out.setAttivo(to_clone.isAttivo());
	out.setCodice(to_clone.getCodice());
	out.setNota(to_clone.getNota());
	out.setTipo(to_clone.getTipo());
	
	return out;
    }
    
    public void reload()
    {
	instance = new FR_Sing();
    }
}