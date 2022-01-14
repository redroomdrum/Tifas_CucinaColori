package silos.query;

import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import silos.beans.SILOS_ProdData;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;

public class SILOS_GestioneQ
{
	private static final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private static final NetLogger netLogger = NetLogger.getInstance();
	
	public static ArrayList<SILOS_ProdData> getDatiSilos()
	{
		String sql_select = "SELECT codice, nome, id_progr_cc, data_eliminazione_lotto_manuale " +
				"FROM archivio_prodotti " +
				"WHERE uso = 't' " +
				"AND id_progr_cc IS NOT NULL";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res == null || al_res.isEmpty())
				return null;
			
			ArrayList<SILOS_ProdData> al_out = new ArrayList<>();
			
			for (TreeMap<String, String> tm_res : al_res)
			{
				SILOS_ProdData silosProdData = new SILOS_ProdData();
				
				silosProdData.setCodice(tm_res.get("codice"));
				silosProdData.setNome(tm_res.get("nome"));
				silosProdData.setIdSilos(Integer.parseInt(tm_res.get("id_progr_cc")));
				
				if (tm_res.get("data_eliminazione_lotto_manuale") != null)
					silosProdData.setDataEliminazioneManuale(LocalDateTime.parse(tm_res.get("data_eliminazione_lotto_manuale").split("\\.")[0],
							DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
				
				al_out.add(silosProdData);
			}
			
			al_out.sort(Comparator.comparing(SILOS_ProdData::getIdSilos));
			
			return al_out;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDatiSilos in SILOS_GestioneQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return null;
		}
	}

	public static boolean removeColoranteSilos(int id_silos)
	{
		String sql_update = "UPDATE archivio_prodotti " +
				"SET id_progr_cc = null " +
				"WHERE id_progr_cc = " + id_silos;
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo removeColoranteSilos in SILOS_GestioneQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_update);
			
			return false;
		}
	}
	
	public static boolean checkProdottoSel(String codice_prod)
	{
		String sql_select = "SELECT * " +
				"FROM archivio_prodotti " +
				"WHERE codice = '" + codice_prod + "' " +
				"AND id_progr_cc IS NULL " +
				"AND tipo = 'colorante'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			return !al_res.isEmpty();
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo checkProdottoSel in SILOS_GestioneQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return false;
		}
	}

	public static boolean changeColoranteSilos(int id_silos, String colorante_new)
	{
		boolean res_remove = removeColoranteSilos(id_silos);
		
		if (!res_remove)
			return false;
		
		String sql_update = "UPDATE archivio_prodotti " +
				"SET id_progr_cc = " + id_silos + ", data_eliminazione_lotto_manuale = now() " +
				"WHERE codice = '" + colorante_new + "' ";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo changeColoranteSilos in SILOS_GestioneQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_update);
			
			return false;
		}
	}
}