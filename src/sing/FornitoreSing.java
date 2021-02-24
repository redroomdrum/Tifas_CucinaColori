package sing;

import device.utils.CustomLogger;
import fornitore.beans.Fornitore;
import fornitore.beans.FornitoreProdotto;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class FornitoreSing
{
	
	private static FornitoreSing instance = null;
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final ArrayList<Fornitore> al_fornitori = new ArrayList<>();
	private final ArrayList<FornitoreProdotto> al_prodotti = new ArrayList<>();
	
	private FornitoreSing()
	{
		loadListaFornitori();
		loadDatiProd2Fornitore();
	}
	
	public static FornitoreSing getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new FornitoreSing();
		
		return instance;
	}
	
	public ArrayList<Fornitore> getListaFornitori()
	{
		return al_fornitori;
	}
	
	private void loadListaFornitori()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT * " +
					"FROM fornitore ";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				Fornitore f = new Fornitore();
				
				f.setNome(tm.get("nome"));
				f.setEmail(tm.getOrDefault("email", ""));
				f.setEmailMSDS(tm.getOrDefault("email_msds", ""));
				f.setCodice(tm.get("codice"));
				f.setAttivo(tm.get("attivo").equals("t"));
				f.setTelefono(tm.getOrDefault("telefono", ""));
				
				al_fornitori.add(f);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private void loadDatiProd2Fornitore()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT ap.nome, ap.codice, p2f.codice_fornitore "
					+ "FROM archivio_prodotti ap, archivio_prodotti2fornitore p2f "
					+ "WHERE ap.codice = p2f.codice_prodotto";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				FornitoreProdotto fp = new FornitoreProdotto();
				
				fp.setCodiceProdotto(tm.get("ap.codice"));
				fp.setNomeProdotto(tm.get("ap.nome"));
				fp.addFornitore(getFornitoreByCodice(tm.getOrDefault("p2f.codice_fornitore", "")));
				
				al_prodotti.add(fp);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	public Fornitore getFornitoreByCodice(String codice_fornitore)
	{
		for (Fornitore f : al_fornitori)
			if (f.getCodice().equals(codice_fornitore))
				return f;
		
		return null;
	}
	
	public ArrayList<Fornitore> getFornitoreByCodiceProdotto(String codice_prodotto)
	{
		for (FornitoreProdotto fp : al_prodotti)
			if (fp.getCodiceProdotto().equals(codice_prodotto))
				return fp.getListaFornitori();
		
		return null;
	}
	
	public Fornitore getFornitoreByNome(String nome_fornitore)
	{
		for (Fornitore f : al_fornitori)
			if (f.getNome().equals(nome_fornitore))
				return f;
			
		return null;
	}
	
	public FornitoreProdotto getProdottoByCodici(String s_codice_prodotto, String s_codice_fornitore)
	{
		for (FornitoreProdotto fp : al_prodotti)
			if (fp.getCodiceProdotto().equals(s_codice_prodotto) && isFornitorePresente(fp.getListaFornitori(), s_codice_fornitore))
				return fp;
		
		return null;
	}
	
	private boolean isFornitorePresente(ArrayList<Fornitore> al_for, String codice_fornitore)
	{
		for (Fornitore f : al_for)
			if (f.getCodice().equals(codice_fornitore))
				return true;
		
		return false;
	}
	
	public boolean isFornitorePresente(String codice_fornitore)
	{
		for (Fornitore f : al_fornitori)
			if (f.getCodice().equals(codice_fornitore))
				return true;
		
		return false;
	}
	
	public boolean deleteFornitore(String codice)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE fornitore " +
					"SET attivo = 'f' " +
					"WHERE codice = '" + codice + "'";
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
			
			return false;
		}
	}
	
	public boolean updateFornitore(Fornitore fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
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
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
	
	public boolean insertFornitore(Fornitore fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_insert = new ArrayList<>();
			TreeMap<String, String> tm_insert = new TreeMap<>();
			
			tm_insert.put("codice", fornitore.getCodice());
			tm_insert.put("nome", fornitore.getNome());
			tm_insert.put("email", fornitore.getEmail());
			
			if (fornitore.getEmailMSDS() != null && !fornitore.getEmailMSDS().isEmpty())
				tm_insert.put("email_msds", fornitore.getEmailMSDS());
			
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
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
}