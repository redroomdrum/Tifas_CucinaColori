package sing;

import cucinacolorigestione.Prodotto;
import fornitore.FornitoreProdotto;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.TreeMap;
import java.util.Vector;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

public class ListaProdottiSing 
{
    private static ListaProdottiSing istance = null;
    private ArrayList<Prodotto> prodotti_in_uso = new ArrayList<>();
    private ArrayList<Prodotto> prodotti_totale = new ArrayList<>();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    
    private ListaProdottiSing() 
    {
        setListaProdotti();
    }
    
    public static ListaProdottiSing getIstance()
    {
        if (istance == null)
            istance = new ListaProdottiSing();
        
        return istance;
    }
    
    private void setListaProdotti()
    {
        try
        {
            my.metodi.ConnessionePG conn = new my.metodi.ConnessionePG(dbTifas);
            String sql_select_prodotti = "SELECT ap.codice, ap.nome, f.nome, ap.uso,"
                    + " ap.data_eliminazione_lotto_manuale "
                    + " FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f,"
                    + " fornitore f "
                    + " WHERE ap.codice = ap2f.codice_prodotto "
                    + " AND ap2f.codice_fornitore = f.codice"
                    + " AND ap.codice != '1' ";
            System.out.println(sql_select_prodotti);
            
            Vector v_par = new Vector();
            v_par.add("codice");   
            v_par.add("nome");
            v_par.add("fornitore");
            v_par.add("uso");
            v_par.add("data fine");
            
            Vector v_res = conn.getResult(sql_select_prodotti, v_par);
            
            if (v_res.size() > 0)
            {
                for (Object o : v_res)
                {
                    Hashtable ht = (Hashtable)o;
                    Prodotto p_temp = new Prodotto();
                    String codice = (String)ht.get("codice");
                    String nome = (String)ht.get("nome");
                    String fornitore = (String)ht.get("fornitore");
                    String uso_temp = (String)ht.get("uso");
                    boolean uso = uso_temp.equals("t");
                    String data_fine = (String)ht.get("data fine");
                                        
                    p_temp.setCodice(codice);
                    p_temp.setNome(nome);
                    p_temp.setFornitore(fornitore);
                    p_temp.setUso(uso);
                    p_temp.setDataFineUsoManuale(data_fine);
                    
                    if (uso)
                        prodotti_in_uso.add(p_temp);
                    
                    prodotti_totale.add(p_temp);
                }
            }
            
            conn.close();
        } 
        catch (SQLException ex)
        {
            System.err.println(ex.getMessage());
        }
    }
    
    public Vector getProdottiRicerca(String s, boolean in_uso)
    {
        Vector v_temp = new Vector();
        s = s.toUpperCase();
        String[] s_split = s.split(" ");
        ArrayList<Prodotto> prodotti = new ArrayList<>();
        
        if (in_uso)
            prodotti = prodotti_in_uso;
        else
            prodotti = prodotti_totale;
        
        for (Prodotto p : prodotti)
        {
            boolean to_insert = false;
            boolean[] inserire = new boolean[s_split.length];

            for (int i = 0; i < inserire.length; i++)
                inserire[i] = false;
            
            for (int i = 0; i < s_split.length; i++)
                inserire[i] = p.getNome().contains(s_split[i]) || p.getCodice().contains(s_split[i]);
            
            to_insert = inserire[0];
            for (int i = 1; i < inserire.length; i++)
                to_insert = to_insert && inserire[i];
            
            if (to_insert)
                v_temp.add(p);
        }
        
        return v_temp;
    }
    
    public Prodotto getProdottoByCodice(String codice)
    {
        ArrayList<Prodotto> al = new ArrayList<>();
        
        al = prodotti_totale;
        
        for (Prodotto p : al)
        {
            if (p.getCodice().equals(codice))
                return p;
        }
        
        return null;
    }
    
    public Prodotto getProdottoByName(String nome)
    {
        ArrayList<Prodotto> al = new ArrayList<>();
        
        al = prodotti_totale;
        
        for (Prodotto p : al)
        {
            if (p.getNome().equals(nome))
                return p;
        }
        
        return null;
    }
            
    public boolean isEliminatoLottoManuale(String s_codice)
    {
        boolean out = false;
        ArrayList<Prodotto> al = new ArrayList<>();
        
        al = prodotti_totale;
        
        for (Prodotto p : al)
        {
            if (p.getCodice().equals(s_codice))
                if (p.getDataFineUsoManuale() != null)
                    return true;
        }
        
        return out;
    }
    
    public boolean isEliminatoLottoManuale(String s_codice, String s_data)
    {
        boolean out = false;
        ArrayList<Prodotto> al = new ArrayList<>();
        
        al = prodotti_totale;
        
        for (Prodotto p : al)
        {
            if (p.getCodice().equals(s_codice))
                if (p.getDataFineUsoManuale() != null)
                {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        String s_data_p = p.getDataFineUsoManuale();

                        if (sdf.parse(s_data).getTime() > sdf.parse(s_data_p).getTime())                    
                            return true;
                        else
                            return false;
                    } catch (ParseException ex) {
                        System.err.println(ex.getMessage());
                    }
                }
        }
        
        return out;
    }
    
    public void reload()
    {
	prodotti_in_uso = new ArrayList<>();
	prodotti_totale = new ArrayList<>();
	setListaProdotti();
    }
    
    public TreeMap<String, String> copiaProdotto(String codice, String fornitore, Integer copyType)
    {
	if (copyType == 0)
	    return copiaProdotto(codice);
	
	return getProdottoReso(codice, fornitore);
    }
    
    private TreeMap<String, String> copiaProdotto(String codice)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT * "
		    + "FROM archivio_prodotti "
		    + "WHERE codice = '" + codice + "'";
	    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
	    
	    con.close();
	    
	    if (al_res == null || al_res.size() != 1)
		return null;
	    
	    return al_res.get(0);
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	    
	    return null;
	}
    }
    
    private TreeMap<String, String> getProdottoReso(String codice, String fornitore)
    {
	TreeMap<String, String> tm_out = new TreeMap<>();
	FornitoreProdotto prod = FornitoreSing.getInstance().getProdottoByCodici(codice, fornitore);
	
	if (prod == null)
	    return null;
	
	tm_out.put("prodotto", prod.getCodiceProdotto() + " - " + prod.getNomeProdotto());
	tm_out.put("fornitore", fornitore);
	
	return tm_out;
    }
}