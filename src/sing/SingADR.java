package sing;

import adr.ADR_Classi;
import adr.ADR_Imballaggio;
import adr.ADR_Trasporto;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class SingADR 
{
    private static SingADR instance = null;
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private ArrayList<ADR_Classi> al_classi = new ArrayList<>();
    private ArrayList<ADR_Trasporto> al_trasporto = new ArrayList<>();
    private ArrayList<ADR_Imballaggio> al_imballaggio = new ArrayList<>();
    
    private SingADR()
    {
	loadClassi();
	loadTrasporto();
	loadImballaggio();
    }
    
    public static SingADR getInstance(boolean reload)
    {
	if (instance == null || reload)
	    instance = new SingADR();
	
	return instance;
    }
    
    private void loadClassi()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT * "
		    + "FROM archivio_prodotti_adr_classi";
	    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
	    
	    con.close();
	    
	    for (TreeMap<String, String> tm : al_res)
	    {
		int id = Integer.parseInt(tm.get("id"));
		String numero_classe = tm.get("numero_classe");
		String descrizione = tm.get("descrizione");
		ADR_Classi adr_c = new ADR_Classi();
		
		adr_c.setId(id);
		adr_c.setDescrizione(descrizione);
		adr_c.setNumeroClasse(numero_classe);
		
		al_classi.add(adr_c);
	    }
	    
	    al_classi.sort(new Comparator<ADR_Classi>()
	    {
		@Override
		public int compare(ADR_Classi o1, ADR_Classi o2)
		{
		    return o1.getId().compareTo(o2.getId());
		}
	    });
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private void loadTrasporto()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT * "
		    + "FROM archivio_prodotti_adr_trasporto";
	    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
	    
	    con.close();
	    
	    for (TreeMap<String, String> tm : al_res)
	    {
		int id = Integer.parseInt(tm.get("id"));
		int numero_categoria = Integer.parseInt(tm.get("numero_categoria"));
		String descrizione = tm.get("descrizione");
		ADR_Trasporto adr_t = new ADR_Trasporto();
		
		adr_t.setId(id);
		adr_t.setDescrizione(descrizione);
		adr_t.setNumeroCategoria(numero_categoria);
		
		al_trasporto.add(adr_t);
	    }
	    
	    al_trasporto.sort(new Comparator<ADR_Trasporto>()
	    {
		@Override
		public int compare(ADR_Trasporto o1, ADR_Trasporto o2)
		{
		    return o1.getId().compareTo(o2.getId());
		}
	    });
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private void loadImballaggio()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT * "
		    + "FROM archivio_prodotti_adr_imballaggio";
	    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
	    
	    con.close();
	    
	    for (TreeMap<String, String> tm : al_res)
	    {
		int id = Integer.parseInt(tm.get("id"));
		String descrizione = tm.get("descrizione");
		ADR_Imballaggio adr_i = new ADR_Imballaggio();
		
		adr_i.setId(id);
		adr_i.setDescrizione(descrizione);
		
		al_imballaggio.add(adr_i);
	    }
	    
	    al_imballaggio.sort(new Comparator<ADR_Imballaggio>()
	    {
		@Override
		public int compare(ADR_Imballaggio o1, ADR_Imballaggio o2)
		{
		    return o1.getId().compareTo(o2.getId());
		}
	    });
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    public ArrayList<ADR_Classi> getClassi()
    {
	return al_classi;
    }
    
    public ArrayList<ADR_Trasporto> getTrasporti()
    {
	return al_trasporto;
    }
    
    public ArrayList<ADR_Imballaggio> getImballaggi()
    {
	return al_imballaggio;
    }
}