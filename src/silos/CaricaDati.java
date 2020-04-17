package silos;

import fornitore.Fornitore;
import my.metodi.ConnessionePG;
import my.metodi.Logging;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sing.FornitoreSing;

import java.io.File;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.TreeMap;

public class CaricaDati
{
	private Metodi metodi = new Metodi();
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String databasePath = "";
	private TreeMap<Integer, String> tm_silos2prod = new TreeMap<>();
	
	public CaricaDati(String db_path)
	{
		databasePath = db_path;
	}
	
	public void run()
	{
		/*if (!isDataOkForLoading())
			return;*/
		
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
			calendar.setTime(new SimpleDateFormat("yyyy-MM-dd").parse(metodi.getDataITACorrente(SwitchDB.getIstance().getDbTifas())));
		}
		catch (ParseException e)
		{
			return false;
		}
		
		return calendar.get(Calendar.DAY_OF_MONTH) == 1;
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
			Logging.getInstance("CucinaColori").addLogString("Errore scarico dati db Tifas: " + e.getMessage());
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
			String sql_select = "SELECT PROD, GATT " +
					"FROM Stock";
			System.out.println(sql_select);
			ResultSet rs = stmt.executeQuery(sql_select);
			
			while (rs.next())
			{
				SilosData silosData = new SilosData();
				
				silosData.setIdSilos(Integer.parseInt(rs.getString(1).trim()));
				silosData.setQta(Double.parseDouble(Float.toString(rs.getFloat(2))));
				
				al_out.add(silosData);
			}
			
			rs.close();
			connection.close();
			
			return al_out;
		}
		catch (ClassNotFoundException | SQLException e)
		{
			e.printStackTrace();
			Logging.getInstance("CucinaColori").addLogString("Errore lettura db Paradox: " + e.getMessage());
			
			return null;
		}
	}
	
	private int getQtaRowPosition(String[] spl)
	{
		for (int i = 0; i < spl.length; i++)
			if (spl[i].trim().equals("False") || spl[i].trim().equals("True"))
				return i - 1;
		
		return -1;
	}
	
	private void inserisciDati(ArrayList<SilosData> al_dati)
	{
		if (al_dati == null || al_dati.isEmpty())
			return;
		
		try
		{
			ArrayList<TreeMap<String, String>> al_insert = new ArrayList<>();
			
			for (SilosData silosData : al_dati)
			{
				String codice_prodotto = tm_silos2prod.get(silosData.getIdSilos());
				
				if (codice_prodotto != null)
				{
					ArrayList<Fornitore> al_fornitore = FornitoreSing.getInstance().getFornitoreByCodiceProdotto(codice_prodotto);
					
					if (al_fornitore != null && !al_fornitore.isEmpty())
					{
						TreeMap<String, String> tm_insert = new TreeMap<>();
						
						tm_insert.put("codice_prodotto", codice_prodotto);
						tm_insert.put("codice_fornitore", al_fornitore.get(0).getCodice());
						tm_insert.put("giac", Double.toString(silosData.getQta()));
						
						al_insert.add(tm_insert);
					}
				}
			}
			
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.insertAl(al_insert, "prodotti_silos");
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			Logging.getInstance("CucinaColori").addLogString("Errore caricamento dati db Paradox in db Tifas: " + ex.getMessage());
		}
	}
}