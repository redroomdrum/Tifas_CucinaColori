package sing;

import device.utils.CustomLogger;
import frasi_rischio.beans.FR_Frasi;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class FR_Sing
{
	private static FR_Sing instance = null;
	private final TreeMap<String, ArrayList<FR_Frasi>> tm_dati = new TreeMap<>();
	private final TreeMap<String, ArrayList<FR_Frasi>> tm_lista_frasi = new TreeMap<>();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final NetLogger netLogger = NetLogger.getInstance();
	
	private FR_Sing()
	{
		loadListaFrasi();
		loadListaProdotti2Frasi();
	}
	
	public static FR_Sing getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new FR_Sing();
		
		return instance;
	}
	
	private void loadListaProdotti2Frasi()
	{
		String sql_select = "SELECT p2f.codice_prodotto, p2f.codice_fornitore, "
				+ " pf.codice, pf.tipo, pf.nota, pf.attivo "
				+ "FROM prodotti2frasi p2f, prodotti_frasi pf "
				+ "WHERE p2f.valore = pf.codice "
				+ "ORDER BY p2f.codice_prodotto, pf.codice";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (!al_res.isEmpty())
				for (TreeMap<String, String> tm : al_res)
				{
					FR_Frasi frase = new FR_Frasi();
					
					frase.setCodice(tm.get("pf.codice"));
					frase.setTipo(tm.get("pf.tipo"));
					frase.setNota(tm.get("pf.nota"));
					frase.setAttivo(tm.get("pf.attivo").equals("t"));
					
					String codice_prodotto = tm.get("p2f.codice_prodotto");
					String codice_fornitore = tm.get("p2f.codice_fornitore");
					ArrayList<FR_Frasi> al_frasi = tm_dati.getOrDefault(codice_prodotto + "." + codice_fornitore, new ArrayList<>());
					
					al_frasi.add(frase);
					
					tm_dati.put(codice_prodotto + "." + codice_fornitore, al_frasi);
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadListaProdotti2Frasi in FR_Sing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadListaFrasi()
	{
		String sql_select = "SELECT * "
				+ "FROM prodotti_frasi "
				+ "WHERE attivo = 't' "
				+ "ORDER BY codice";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> tm : al_res)
			{
				FR_Frasi frase = new FR_Frasi();
				
				frase.setCodice(tm.get("codice"));
				frase.setTipo(tm.get("tipo"));
				frase.setNota(tm.get("nota"));
				frase.setAttivo(tm.get("attivo").equals("t"));
				
				ArrayList<FR_Frasi> al_frasi = tm_lista_frasi.getOrDefault(tm.get("tipo"), new ArrayList<>());
				
				al_frasi.add(frase);
				tm_lista_frasi.put(tm.get("tipo"), al_frasi);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadListaProdotti2Frasi in FR_Sing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	public ArrayList<FR_Frasi> getListaFrasiByCodici(String codice, String fornitore)
	{
		return tm_dati.getOrDefault(codice + "." + fornitore, new ArrayList<>());
	}
	
	public ArrayList<String> getListaProdottiByFrase(String frase)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		for (Map.Entry<String, ArrayList<FR_Frasi>> entry : tm_dati.entrySet())
			for (FR_Frasi frasi : entry.getValue())
				if (frasi.getCodice().equals(frase))
					al_out.add(entry.getKey());
		
		return al_out;
	}
	
	public ArrayList<FR_Frasi> getListaFrasiByTipo(String tipo)
	{
		return tm_lista_frasi.getOrDefault(tipo, new ArrayList<>());
	}
	
	public TreeMap<String, ArrayList<FR_Frasi>> getListaFrasi()
	{
		return tm_lista_frasi;
	}
	
	public ArrayList<FR_Frasi> filtraFrasi(ArrayList<FR_Frasi> frasi, String filtro)
	{
		if (filtro == null || filtro.trim().isEmpty())
			return frasi;
		
		ArrayList<FR_Frasi> al_out = new ArrayList<>();
		
		filtro = filtro.toLowerCase();
		
		for (FR_Frasi frase : frasi)
		{
			boolean b_ok = true;
			String[] spl_filtro = filtro.split(" ");
			
			for (String s : spl_filtro)
			{
				s = s.trim();
				
				if (!frase.getCodice().toLowerCase().contains(s) && !frase.getNota().toLowerCase().contains(s))
				{
					b_ok = false;
					
					break;
				}
			}
			
			if (b_ok)
				al_out.add(cloneClassFrase(frase));
		}
		
		return al_out;
	}
	
	private FR_Frasi cloneClassFrase(FR_Frasi to_clone)
	{
		FR_Frasi out = new FR_Frasi();
		
		out.setAttivo(to_clone.isAttivo());
		out.setCodice(to_clone.getCodice());
		out.setNota(to_clone.getNota());
		out.setTipo(to_clone.getTipo());
		
		return out;
	}
}