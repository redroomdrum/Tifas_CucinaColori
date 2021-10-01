package info_prod.query;

import metodiFX.utils.DateFunction;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.TreeMap;

public class StoricoPrezziQ
{
	private static final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private static final DateFunction dateFunction = DateFunction.getInstance();
	private static final NetLogger netLogger = NetLogger.getInstance();
	
	public static TreeMap<LocalDate, Double> getStoricoPrezzi(String codice_prodotto, String codice_fornitore)
	{
		String sql_select = "SELECT data, prezzo " +
				"FROM archivio_prezzi " +
				"WHERE codice = '" + codice_prodotto + "' " +
				"AND codice_fornitore = '" + codice_fornitore + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res == null || al_res.isEmpty())
				return new TreeMap<>();
			
			TreeMap<LocalDate, Double> tm_prezzi = new TreeMap<>();
			
			for (TreeMap<String, String> tm_res : al_res)
				tm_prezzi.put(dateFunction.string2LocalDate(tm_res.get("data")), Double.parseDouble(tm_res.get("prezzo")));
			
			return tm_prezzi;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getStoricoPrezzi in StoricoPrezziQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return null;
		}
	}
	
	public static boolean insertPrezzo(String codice_prodotto, String codice_fornitore, String data, double prezzo)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_delete = "DELETE FROM archivio_prezzi "
					+ "WHERE codice = '" + codice_prodotto + "' "
					+ "AND codice_fornitore = '" + codice_fornitore + "' "
					+ "AND data = '" + data + "'";
			
			con.update(sql_delete);
			
			ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
			TreeMap<String, String> tm_row = new TreeMap<>();
			
			tm_row.put("codice", codice_prodotto);
			tm_row.put("prezzo", Double.toString(prezzo));
			tm_row.put("data", data);
			tm_row.put("codice_fornitore", codice_fornitore);
			
			al_row.add(tm_row);
			
			con.insertAl(al_row, "archivio_prezzi");
			
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo insertPrezzo in StoricoPrezziQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, "");
			
			return false;
		}
	}
}