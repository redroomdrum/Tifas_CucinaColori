package frasi_rischio.query;

import device.utils.CustomLogger;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;

public class FR_GestioneQ
{
	private static final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private static final NetLogger netLogger = NetLogger.getInstance();
	
	public static boolean deleteFrase(String codice)
	{
		String sql_update = "UPDATE prodotti_frasi " +
				"SET attivo = 'f' " +
				"WHERE codice = '" + codice + "'";
		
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
			netLogger.addLogString("Errore nel metodo deleteFrase in FR_GestioneQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_update);
			
			return false;
		}
	}
	
	public static boolean updateNotaFrase(String codice, String nota)
	{
		String sql_update = "UPDATE prodotti_frasi " +
				"SET nota = '" + nota + "' " +
				"WHERE codice = '" + codice + "'";
		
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
			netLogger.addLogString("Errore nel metodo updateNotaFrase in FR_GestioneQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_update);
			
			return false;
		}
	}
	
	public static boolean insertNewFrase(String tipo, String codice, String nota)
	{
		String sql_insert = "INSERT INTO prodotti_frasi(codice, tipo, nota, attivo) " +
				"VALUES('" + codice + "', '" + tipo + "', '" + nota + "', 't')";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_insert);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo insertNewFrase in FR_GestioneQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_insert);
			
			return false;
		}
	}
}