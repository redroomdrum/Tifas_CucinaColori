package silos;

import device.utils.CustomLogger;
import fornitore.beans.Fornitore;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sing.FornitoreSing;

import java.io.File;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class CaricaDati
{
	private final Metodi metodi = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final TreeMap<Integer, String> tm_silos2prod = new TreeMap<>();
	private String databasePath = "";
	
	public CaricaDati(String db_path)
	{
		databasePath = db_path;
	}
	
	public void run()
	{
		if (!isDataOkForLoading())
			return;
		
		if (!new File(databasePath).exists())
			return;
		
		loadSilos2Prod();
		inserisciDati(getDati());
	}
	
	private boolean isDataOkForLoading()
	{
		Calendar calendar = Calendar.getInstance();
		
		try
		{
			calendar.setTime(new SimpleDateFormat("dd-MM-yyyy").parse(metodi.getDataITACorrente(dbTifas)));
			calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) - 1);
		}
		catch (ParseException e)
		{
			return false;
		}
		
		int current_month = calendar.get(Calendar.MONTH) + 1;
		int current_year = calendar.get(Calendar.YEAR);
		int month_db = -1;
		int year_db = -1;
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT MAX(pg.data_giacenza) " +
					"FROM prodotti_giacenza_new pg, archivio_prodotti ap, archivio_prodotti2fornitore ap2f " +
					"WHERE pg.codice_prodotto = ap2f.codice_prodotto " +
					"AND pg.codice_fornitore = ap2f.codice_fornitore " +
					"AND pg.codice_prodotto = ap.codice " +
					// MG  archivio_prodotti2fornitore   
					"AND ap.id_progr_cc IS NOT NULL AND ap2f.attivo = 't'";
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			if (v_res != null && !v_res.isEmpty())
			{
				if (v_res.get(0).get("MAX(pg.data_giacenza)") == null || v_res.get(0).get("MAX(pg.data_giacenza)").isEmpty())
					return true;
				
				year_db = Integer.parseInt(v_res.get(0).get("MAX(pg.data_giacenza)").split("-")[0].trim());
				month_db = Integer.parseInt(v_res.get(0).get("MAX(pg.data_giacenza)").split("-")[1].trim());
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore controllo ultima data aggiornamento dati: " + ex.getMessage());
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
		
		if (year_db < current_year)
			return true;
		
		return current_month > month_db;
	}
	
	private String getCurrentDate()
	{
		Calendar calendar = Calendar.getInstance();
		
		try
		{
			calendar.setTime(new SimpleDateFormat("dd-MM-yyyy").parse(metodi.getDataITACorrente(dbTifas)));
			//calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) - 1);
			calendar.set(Calendar.DAY_OF_MONTH, 1);
			
			calendar.set(Calendar.MONTH, 11);
			calendar.set(Calendar.YEAR, 2025);
			
			return new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
		}
		catch (ParseException e)
		{
			return null;
		}
	}
	
	private void loadSilos2Prod()
	{
		try
		{
		    ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT id_progr_cc, codice " +
					"FROM archivio_prodotti " +
					"WHERE id_progr_cc IS NOT NULL";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
		    
		    con.close();
		    
		    if (al_res != null && !al_res.isEmpty())
		    	for (TreeMap<String, String> tm_res : al_res)
			        tm_silos2prod.put(Integer.parseInt(tm_res.get("id_progr_cc")), tm_res.get("codice"));
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore scarico dati db Tifas: " + e.getMessage());
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
	}
	
	private ArrayList<SilosData> getDati()
	{
		try
		{
			ArrayList<SilosData> al_out = new ArrayList<>();
			Class.forName("com.googlecode.paradox.Driver");
			Connection connection = DriverManager.getConnection("jdbc:paradox:" + databasePath);
			Statement stmt = connection.createStatement();
			String sql_select = "SELECT  PROD, GATT " +  //NUMSIL, QTASIL
					"FROM Stock";
			System.out.println(sql_select);
			ResultSet rs = stmt.executeQuery(sql_select);
			
			while (rs.next())
			{
				SilosData silosData = new SilosData();
				
				silosData.setIdSilos(Integer.parseInt(rs.getString(1).trim()));
				silosData.setQta(metodi.approssimaDouble(Double.parseDouble(Float.toString(rs.getFloat(2))), 2));
				
				al_out.add(silosData);
			}
			
			rs.close();
			connection.close();
			
			return al_out;
		}
		catch (ClassNotFoundException | SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore lettura db Paradox: " + e.getMessage());
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog((SQLException) e,"");
			
			return null;
		}
	}
	
	private void inserisciDati(ArrayList<SilosData> al_dati)
	{
		if (al_dati == null || al_dati.isEmpty())
			return;
		
		try
		{
			ArrayList<TreeMap<String, String>> al_insert = new ArrayList<>();
			String data_giac = getCurrentDate();
			
			for (SilosData silosData : al_dati)
			{
				String codice_prodotto = tm_silos2prod.get(silosData.getIdSilos());
				
				if (codice_prodotto != null)
				{
					ArrayList<Fornitore> al_fornitore = FornitoreSing.getInstance(false).getFornitoreByCodiceProdotto(codice_prodotto);
					
					if (al_fornitore != null && !al_fornitore.isEmpty())
					{
						TreeMap<String, String> tm_insert = new TreeMap<>();
						
						tm_insert.put("codice_prodotto", codice_prodotto);
						
						if (codice_prodotto.equals("505057"))
							tm_insert.put("codice_fornitore", "20002809");
						else
							tm_insert.put("codice_fornitore", al_fornitore.get(0).getCodice());
						
						double d_val = metodi.approssimaDouble(silosData.getQta(), 2);
						
						if (d_val != 0)
							d_val += 2;
						
						System.out.println(tm_insert);
						
						tm_insert.put("qta", Double.toString( d_val));
						tm_insert.put("data_giacenza", data_giac);
						tm_insert.put("lotto", getLottoProdotto(codice_prodotto, al_fornitore.get(0).getCodice()));
						
						if (tm_insert.get("lotto") == null)
						{
							System.err.println("ERRORE: " + tm_insert);
							continue;
						}
						
						System.out.println(tm_insert.get("codice_prodotto") + " " + tm_insert.get("data_giacenza") + " " + tm_insert.get("lotto"));
						
						
						if (d_val != 0)
							al_insert.add(tm_insert);
					}
				}
			}
			
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			//TODO: decommentare
			if (!al_insert.isEmpty())
				con.insertAl(al_insert, "prodotti_giacenza_new");
			
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore caricamento dati db Paradox in db Tifas: " + ex.getMessage());
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private String getLottoProdotto(String codice, String fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT lotto " +
					"FROM prodotti_uso_cc " +
					"WHERE id_prodotto = '" + codice + "' " +
					"AND codice_fornitore = '" + fornitore + "' " +
					"AND collocazione = 'Silos' " +
					"AND data_inserimento < '2021-12-31' " +
					"ORDER BY data_inserimento DESC";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				return al_res.get(0).get("lotto");
			
			return null;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			
			return null;
		}
	}
}