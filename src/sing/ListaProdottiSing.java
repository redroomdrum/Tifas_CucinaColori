package sing;

import cucinacolorigestione.Prodotto;
import fornitore.FornitoreProdotto;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.TreeMap;

public class ListaProdottiSing
{
	private static ListaProdottiSing instance = null;
	private ArrayList<Prodotto> prodotti_in_uso = new ArrayList<>();
	private ArrayList<Prodotto> prodotti_totale = new ArrayList<>();
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	
	private ListaProdottiSing()
	{
		setListaProdotti();
	}
	
	public static ListaProdottiSing getInstance()
	{
		if (instance == null)
			instance = new ListaProdottiSing();
		
		return instance;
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
			ArrayList<TreeMap<String, String>> al_res = conn.getResultAlTm(sql_select_prodotti);
			
			conn.close();
			
			if (!al_res.isEmpty())
				for (TreeMap<String, String> tm : al_res)
				{
					Prodotto p_temp = new Prodotto();
					
					p_temp.setCodice(tm.get("ap.codice"));
					p_temp.setNome(tm.get("ap.nome"));
					p_temp.setFornitore(tm.get("f.nome"));
					p_temp.setUso(tm.get("ap.uso").equals("t"));
					p_temp.setDataFineUsoManuale(tm.get("ap.data_eliminazione_lotto_manuale"));
					
					if (p_temp.getUso())
						prodotti_in_uso.add(p_temp);
					
					prodotti_totale.add(p_temp);
				}
		}
		catch (SQLException ex)
		{
			System.err.println(ex.getMessage());
		}
	}
	
	public ArrayList<Prodotto> getProdottiRicerca(String s, boolean in_uso)
	{
		s = s.toUpperCase();
		
		ArrayList<Prodotto> al_out = new ArrayList<>();
		String[] s_split = s.split(" ");
		ArrayList<Prodotto> prodotti = in_uso ? prodotti_in_uso : prodotti_totale;
		
		for (Prodotto p : prodotti)
		{
			boolean to_insert = false;
			boolean[] inserire = new boolean[s_split.length];
			
			for (int i = 0; i < s_split.length; i++)
				inserire[i] = p.getNome().contains(s_split[i]) || p.getCodice().contains(s_split[i]);
			
			to_insert = inserire[0];
			
			for (int i = 1; i < inserire.length; i++)
				to_insert = to_insert && inserire[i];
			
			if (to_insert)
				al_out.add(p);
		}
		
		return al_out;
	}
	
	public Prodotto getProdottoByCodice(String codice)
	{
		for (Prodotto p : prodotti_totale)
			if (p.getCodice().equals(codice))
				return p;
		
		return null;
	}
	
	public Prodotto getProdottoByName(String nome)
	{
		for (Prodotto p : prodotti_totale)
			if (p.getNome().equals(nome))
				return p;
		
		return null;
	}
	
	public boolean isEliminatoLottoManuale(String s_codice)
	{
		for (Prodotto p : prodotti_totale)
			if (p.getCodice().equals(s_codice))
				if (p.getDataFineUsoManuale() != null)
					return true;
		
		return false;
	}
	
	public boolean isEliminatoLottoManuale(String s_codice, String s_data)
	{
		for (Prodotto p : prodotti_totale)
			if (p.getCodice().equals(s_codice))
				if (p.getDataFineUsoManuale() != null)
				{
					try
					{
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
						String s_data_p = p.getDataFineUsoManuale();
						
						return sdf.parse(s_data).getTime() > sdf.parse(s_data_p).getTime();
					}
					catch (ParseException ex)
					{
						System.err.println(ex.getMessage());
					}
				}
		
		return false;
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