package sing;

import adr.beans.ADR_Classi;
import adr.beans.ADR_Imballaggio;
import adr.beans.ADR_Trasporto;
import device.utils.CustomLogger;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class SingADR
{
	private static SingADR instance = null;
	private final NetLogger netLogger = NetLogger.getInstance();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final ArrayList<ADR_Classi> al_classi = new ArrayList<>();
	private final ArrayList<ADR_Trasporto> al_trasporto = new ArrayList<>();
	private final ArrayList<ADR_Imballaggio> al_imballaggio = new ArrayList<>();
	
	private SingADR()
	{
		loadClassi();
		loadTrasporto();
		loadImballaggio();
	}
	
	public static SingADR getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new SingADR();
		
		return instance;
	}
	
	private void loadClassi()
	{
		String sql_select = "SELECT * "
				+ "FROM archivio_prodotti_adr_classi";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				ADR_Classi adr_c = new ADR_Classi();
				
				adr_c.setId(Integer.parseInt(tm.get("id")));
				adr_c.setDescrizione(tm.get("descrizione"));
				adr_c.setNumeroClasse(tm.get("numero_classe"));
				
				al_classi.add(adr_c);
			}
			
			al_classi.sort(Comparator.comparing(ADR_Classi::getId));
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadClassi in SingADR");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadTrasporto()
	{
		String sql_select = "SELECT * "
				+ "FROM archivio_prodotti_adr_trasporto";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				ADR_Trasporto adr_t = new ADR_Trasporto();
				
				adr_t.setId(Integer.parseInt(tm.get("id")));
				adr_t.setDescrizione(tm.get("descrizione"));
				adr_t.setNumeroCategoria(Integer.parseInt(tm.get("numero_categoria")));
				
				al_trasporto.add(adr_t);
			}
			
			al_trasporto.sort(Comparator.comparing(ADR_Trasporto::getId));
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadTrasporto in SingADR");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadImballaggio()
	{
		String sql_select = "SELECT * "
				+ "FROM archivio_prodotti_adr_imballaggio";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				ADR_Imballaggio adr_i = new ADR_Imballaggio();
				
				adr_i.setId(Integer.parseInt(tm.get("id")));
				adr_i.setDescrizione(tm.get("descrizione"));
				
				al_imballaggio.add(adr_i);
			}
			
			al_imballaggio.sort(Comparator.comparing(ADR_Imballaggio::getId));
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadTrasporto in SingADR");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	public ArrayList<ADR_Classi> getClassi()
	{
		return al_classi;
	}
	
	public ArrayList<ADR_Trasporto> getTrasporti()
	{
		return al_trasporto;
	}
	
	public ArrayList<ADR_Imballaggio> getImballaggi()
	{
		return al_imballaggio;
	}
}