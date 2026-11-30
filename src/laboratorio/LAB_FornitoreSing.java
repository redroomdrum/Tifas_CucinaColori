package laboratorio;

import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class LAB_FornitoreSing
{
	
	private static LAB_FornitoreSing instance = null;
	private final String dbLab = SwitchDB.getIstance().getDbLab();
	private final ArrayList<LAB_Fornitore> al_fornitori_lab = new ArrayList<>();
	private final ArrayList<LAB_FornitoreProdotto> al_prodotti_lab = new ArrayList<>();
	private final NetLogger netLogger = NetLogger.getInstance();
	
	private LAB_FornitoreSing()
	{
		loadListaFornitoriLab();
		loadDatiProd2FornitoreLab();
	}
	
	public static LAB_FornitoreSing getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new LAB_FornitoreSing();
		
		return instance;
	}
	
	public ArrayList<LAB_Fornitore> getListaFornitoriLab()
	{
		return al_fornitori_lab;
	}
	
	private void loadListaFornitoriLab()
	{
		String sql_select = "SELECT * " +
				"FROM fornitore ";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbLab);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				LAB_Fornitore f = new LAB_Fornitore();
				
				f.setNome(tm.get("nome"));
				f.setEmail(tm.getOrDefault("email", ""));
				f.setEmailMSDS(tm.getOrDefault("email_msds", ""));
				f.setCodice(tm.get("codice"));
				f.setAttivo(tm.get("attivo").equals("t"));
				f.setTelefono(tm.getOrDefault("telefono", ""));
				
				al_fornitori_lab.add(f);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadListaFornitoriLab in FornitoreSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadDatiProd2FornitoreLab()
	{
		String sql_select = "SELECT ap.nome, ap.codice, p2f.codice_fornitore "
				+ "FROM archivio_prodotti ap, archivio_prodotti2fornitore p2f "
				+ "WHERE ap.codice = p2f.codice_prodotto "
				// MG  archivio_prodotti2fornitore   
				+ "AND p2f.attivo = 't'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbLab);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				LAB_FornitoreProdotto fp = new LAB_FornitoreProdotto();
				
				fp.setCodiceProdotto(tm.get("ap.codice"));
				fp.setNomeProdotto(tm.get("ap.nome"));
				fp.addFornitore(getFornitoreByCodiceLab(tm.getOrDefault("p2f.codice_fornitore", "")));
				
				al_prodotti_lab.add(fp);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadListaFornitori in FornitoreLabSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	public LAB_Fornitore getFornitoreByCodiceLab(String codice_fornitore)
	{
		for (LAB_Fornitore f : al_fornitori_lab)
			if (f.getCodice().equals(codice_fornitore))
				return f;
		
		return null;
	}
	
	public ArrayList<LAB_Fornitore> getFornitoreByCodiceProdottoLab(String codice_prodotto)
	{
		for (LAB_FornitoreProdotto fp : al_prodotti_lab)
			if (fp.getCodiceProdotto().equals(codice_prodotto))
				return fp.getListaFornitori();
		
		return null;
	}
	
	public LAB_Fornitore getFornitoreByNome(String nome_fornitore)
	{
		for (LAB_Fornitore f : al_fornitori_lab)
			if (f.getNome().equals(nome_fornitore))
				return f;
			
		return null;
	}
	
	public LAB_FornitoreProdotto getProdottoByCodici(String s_codice_prodotto, String s_codice_fornitore)
	{
		for (LAB_FornitoreProdotto fp : al_prodotti_lab)
			if (fp.getCodiceProdotto().equals(s_codice_prodotto) && isFornitorePresente(fp.getListaFornitori(), s_codice_fornitore))
				return fp;
		
		return null;
	}
	
	private boolean isFornitorePresente(ArrayList<LAB_Fornitore> al_for, String codice_fornitore)
	{
		for (LAB_Fornitore f : al_for)
			if (f.getCodice().equals(codice_fornitore))
				return true;
		
		return false;
		
	}
	
	public boolean isFornitorePresente(String codice_fornitore)
	{
		for (LAB_Fornitore f : al_fornitori_lab)
			if (f.getCodice().equals(codice_fornitore))
				return true;
		
		return false;
	}
	
	public boolean deleteFornitore(String codice)
	{
		String sql_update = "UPDATE fornitore " +
				"SET attivo = 'f' " +
				"WHERE codice = '" + codice + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbLab);
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo deleteFornitore in FornitoreSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_update);
			
			return false;
		}
	}
	
	public boolean updateFornitore(LAB_Fornitore fornitore)
	{
		String sql_update = "UPDATE fornitore " +
				"SET nome = '" + fornitore.getNome() + "', " +
				"email = '" + fornitore.getEmail() + "'";
		
		if (fornitore.getEmailMSDS() != null && !fornitore.getEmailMSDS().isEmpty())
			sql_update += ", email_msds = '" + fornitore.getEmailMSDS() + "' ";
		else
			sql_update += ", email_msds = null ";
		
		if (fornitore.getTelefono() != null && !fornitore.getTelefono().isEmpty())
			sql_update += ", telefono = '" + fornitore.getTelefono() + "' ";
		else
			sql_update += ", telefono = null ";
		
		sql_update += "WHERE codice = '" + fornitore.getCodice() + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbLab);
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo updateFornitore in FornitoreSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_update);
			
			return false;
		}
	}
	
	public boolean insertFornitore(LAB_Fornitore fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbLab);
			ArrayList<TreeMap<String, String>> al_insert = new ArrayList<>();
			TreeMap<String, String> tm_insert = new TreeMap<>();
			
			tm_insert.put("codice", fornitore.getCodice());
			tm_insert.put("nome", fornitore.getNome());
			tm_insert.put("email", fornitore.getEmail());
			
			if (fornitore.getTelefono() != null && !fornitore.getTelefono().isEmpty())
				tm_insert.put("telefono", fornitore.getTelefono());
			
			al_insert.add(tm_insert);
			
			con.insertAl(al_insert, "fornitore");
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo insertFornitore in FornitoreSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, "");
			
			return false;
		}
	}
}