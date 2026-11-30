package sing;

import cucinacolorigestione.beans.Prodotto;
import fornitore.beans.FornitoreProdotto;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;

public class ListaProdottiSing
{
	private static ListaProdottiSing instance = null;
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final NetLogger netLogger = NetLogger.getInstance();
	private ArrayList<Prodotto> prodotti_in_uso = new ArrayList<>();
	private ArrayList<Prodotto> prodotti_totale = new ArrayList<>();
	private ArrayList<Prodotto> prodotti_archivio = new ArrayList<>();
	
	private ListaProdottiSing()
	{
		setListaProdottiArchivio();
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
		//MG : modifica archivio_prodotti2fornitore
		String sql_select_prodotti = "SELECT ap.codice, ap.nome, f.nome, ap.uso,ap2f.attivo," 
				+ " ap.data_eliminazione_lotto_manuale, ap.tipo, ap.classe, ap.classe_spec, ap.data_fine_utilizzo "
				+ " FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f,"
				+ " fornitore f "
				+ " WHERE ap.codice = ap2f.codice_prodotto "
				+ " AND ap2f.codice_fornitore = f.codice"
				+ " AND ap.codice != '1' "
				+ " AND f.attivo='t' "
				+ " ORDER BY ap.codice";
		
		try
		{
			ConnessionePG conn = new ConnessionePG(dbTifas);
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
					p_temp.setAttivoFornitore(tm.get("ap2f.attivo") == null || tm.get("ap2f.attivo").equals("t")); //MG : modifica archivio_prodotti2fornitore
					p_temp.setDataFineUsoManuale(tm.get("ap.data_eliminazione_lotto_manuale"));
					p_temp.setTipo(tm.get("ap.tipo"));
					p_temp.setDataFineUtilizzo(tm.get("ap.data_fine_utilizzo"));
					p_temp.setClasse(tm.get("ap.classe"));
					
					if (tm.get("ap.classe_spec") != null)
						p_temp.setClasseSpec(tm.get("ap.classe_spec"));
					
					if (p_temp.getUso())
						prodotti_in_uso.add(p_temp);
					
					prodotti_totale.add(p_temp);
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo setListaProdotti in ListaProdottiSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select_prodotti);
		}
	}
	
	private void setListaProdottiArchivio()
	{
		String sql_select = "SELECT * " +
				"FROM archivio_prodotti " +
				"WHERE codice NOT LIKE '%TEMP%' " +
				"AND codice != '1' ";
		
		try
		{
		    ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
		    
		    con.close();
		    
		    if (al_res != null && !al_res.isEmpty())
		    	for (TreeMap<String, String> tm_res : al_res)
			    {
			    	Prodotto prodotto = new Prodotto();
			    	
			    	prodotto.setCodice(tm_res.get("codice"));
			    	prodotto.setNome(tm_res.get("nome"));
			    	prodotto.setUso(tm_res.get("uso").equals("t"));
			    	prodotto.setClasse(tm_res.get("classe"));
			    	prodotto.setClasseSpec(tm_res.get("classe_spec"));
			    	prodotto.setTipo(tm_res.get("tipo"));
			    	
			    	if (tm_res.get("id_progr_cc") != null)
			    		prodotto.setSilos(Integer.parseInt(tm_res.get("id_progr_cc")));
			    	
			    	prodotti_archivio.add(prodotto);
			    }
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
			netLogger.addLogString("Errore nel metodo setListaProdottiArchivio in ListaProdottiSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
		}
	}
	
	public ArrayList<Prodotto> getListaProdottiInUso()
	{
		return prodotti_in_uso;
	}

	public ArrayList<Prodotto> getListaProdotti()
	{
		return prodotti_totale;
	}
	
	// MG  archivio_prodotti2fornitore   
	public ArrayList<Prodotto> getProdottiRicerca(String s, boolean in_uso)
	{
		return getProdottiRicerca(s, in_uso, false);
	}
	
	// MG  archivio_prodotti2fornitore   
	public ArrayList<Prodotto> getProdottiRicerca(String s, boolean in_uso, boolean soloAttivi)
	{
		s = s.toUpperCase();
		
		ArrayList<Prodotto> al_out = new ArrayList<>();
		String[] s_split = s.split(" ");
		ArrayList<Prodotto> prodotti = in_uso ? prodotti_in_uso : prodotti_totale;
		
		for (Prodotto p : prodotti)
		{
			// MG  archivio_prodotti2fornitore   
			if (soloAttivi && !p.isAttivoFornitore())
				continue;
			
			boolean to_insert;
			boolean[] inserire = new boolean[s_split.length];
			
			for (int i = 0; i < s_split.length; i++)
				inserire[i] = p.getNome().contains(s_split[i]) || p.getCodice().contains(s_split[i]);
			
			to_insert = inserire[0];
			
			for (int i = 1; i < inserire.length; i++)
				to_insert = to_insert && inserire[i];
			
			if (to_insert)
				al_out.add(p);
		}
		
		al_out.sort(Comparator.comparing(Prodotto::getCodice));
		
		return al_out;
	}
	
	public boolean isEliminatoLottoManuale(String s_codice)
	{
		for (Prodotto p : prodotti_totale)
			if (p.getCodice().equals(s_codice))
				if (p.getDataFineUsoManuale() != null)
					return true;
		
		return false;
	}
	
	public void reload()
	{
		prodotti_in_uso = new ArrayList<>();
		prodotti_totale = new ArrayList<>();
		prodotti_archivio = new ArrayList<>();
		setListaProdotti();
		setListaProdottiArchivio();
	}
	
	public TreeMap<String, String> copiaProdotto(String codice, String fornitore, Integer copyType)
	{
		if (copyType == 0)
			return copiaProdotto(codice);
		
		return getProdottoReso(codice, fornitore);
	}
	
	private TreeMap<String, String> copiaProdotto(String codice)
	{
		String sql_select = "SELECT * "
				+ "FROM archivio_prodotti "
				+ "WHERE codice = '" + codice + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res == null || al_res.size() != 1)
				return null;
			
			return al_res.get(0);
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo copiaProdotto in ListaProdottiSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
			
			return null;
		}
	}
	
	private TreeMap<String, String> getProdottoReso(String codice, String fornitore)
	{
		TreeMap<String, String> tm_out = new TreeMap<>();
		FornitoreProdotto prod = FornitoreSing.getInstance(false).getProdottoByCodici(codice, fornitore);
		
		if (prod == null)
			return null;
		
		tm_out.put("prodotto", prod.getCodiceProdotto() + " - " + prod.getNomeProdotto());
		tm_out.put("fornitore", fornitore);
		
		return tm_out;
	}
	
	public boolean isProdottoPresente(String codice)
	{
		for (Prodotto prodotto : prodotti_archivio)
			if (prodotto.getCodice().equals(codice))
				return true;
		
		return false;
	}
	
	public ArrayList<Prodotto> getListaProdottiFiltro(String tipo, String classe, String classe_spec, String start_prod)
	{
		ArrayList<Prodotto> al_out = new ArrayList<>();
		
		for (Prodotto prodotto : prodotti_archivio)
			if (prodotto.getTipo() != null && prodotto.getTipo().equals(tipo) &&
					prodotto.getClasse() != null && prodotto.getClasse().equals(classe) &&
					prodotto.getClasseSpec() != null && prodotto.getClasseSpec().equals(classe_spec) &&
					!prodotto.getCodice().contains("TEMP"))
			{
				if (start_prod == null)
					al_out.add(prodotto);
				else if (prodotto.getCodice().startsWith(start_prod))
					al_out.add(prodotto);
			}
		
		al_out.sort(Comparator.comparing(Prodotto::getCodice));
		
		return al_out;
	}
	
	public ArrayList<Prodotto> getListaProdottiArchivio()
	{
		return prodotti_archivio;
	}
	
	public Prodotto getProdottoByCodici(String codice_prod, String codice_fornitore)
	{
		for (Prodotto prodotto : prodotti_totale)
			if (prodotto.getCodice().equals(codice_prod) &&
					(codice_fornitore == null ||
							FornitoreSing.getInstance(false).getFornitoreByNome(prodotto.getFornitore()).getCodice().equals(codice_fornitore)))
				return prodotto;
			
		return null;
	}
}