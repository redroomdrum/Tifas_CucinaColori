package silos;

import fornitore.Fornitore;
import my.metodi.ConnessionePG;
import my.metodi.Logging;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import sing.FornitoreSing;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.TreeMap;

/*
lettura da Paradox: http://www.sportamok.com/development/delphi/8-paradox-dbase-reader ->
"C:\path\to\paradox-dbase-reader\paradox-dbase-reader.exe" -C -q -i "C:\path\to\database\input.DB" -o "C:\path\dir\out" -f text -e
*/

public class CaricaDati
{
	private Metodi metodi = new Metodi();
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String databasePath = "";
	private String databaseReader = "";
	private String databaseOut = "";
	private TreeMap<Integer, String> tm_silos2prod = new TreeMap<>();
	
	public CaricaDati(String db_path, String db_reader, String db_out)
	{
		databasePath = db_path;
		databaseReader = db_reader;
		databaseOut = db_out;
	}
	
	public void run()
	{
		if (!isDataOkForLoading())
			return;
		
		if (!new File(databasePath).exists() &&
				!new File(databaseReader).exists())
			return;
		
		if (!convertParadoxDB())
			return;
		
		databaseOut += "\\Stock.txt";
		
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
	
	private boolean convertParadoxDB()
	{
		String path_exec = "\"" + databaseReader + "\" -C -q -i \"" + databasePath + "\" -o \"" + databaseOut + "\" -f text -e";
		
		try
		{
			ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", path_exec);
			Process process = builder.start();
			
			process.waitFor();
			
			return true;
		}
		catch (IOException | InterruptedException e)
		{
			e.printStackTrace();
			Logging.getInstance("CucinaColori").addLogString("Errore lettura db Paradox: " + e.getMessage());
			
			return false;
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
			Logging.getInstance("CucinaColori").addLogString("Errore scarico dati db Tifas: " + e.getMessage());
		}
	}
	
	private ArrayList<SilosData> getDati()
	{
		if (!new File(databaseOut).exists())
			return null;
		
		try
		{
			ArrayList<String> al_lines = new ArrayList<>(Files.readAllLines( new File(databaseOut).toPath()));
			ArrayList<SilosData> al_out = new ArrayList<>();
			
			for (String s : al_lines)
			{
				s = s.trim().replaceAll("\\s+", " ").trim();
				
				String[] spl = s.split(" ");
				
				if (!spl[0].trim().isEmpty() && !spl[0].trim().equals("PROD"))
				{
					SilosData silosData = new SilosData();
					
					silosData.setIdSilos(Integer.parseInt(spl[0].trim()));
					silosData.setQta(Double.parseDouble(spl[getQtaRowPosition(spl)].trim().replace(",", ".")));
					
					al_out.add(silosData);
				}
			}
			
			return al_out;
		}
		catch (IOException | ArrayIndexOutOfBoundsException e)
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