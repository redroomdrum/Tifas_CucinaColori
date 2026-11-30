package sing;

import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import schede.beans.ProdottoScheda;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class MSDS_Sing
{
	private static MSDS_Sing instance = null;
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final NetLogger netLogger = NetLogger.getInstance();
	private ArrayList<ProdottoScheda> al_schede_prod = new ArrayList<>();
	
	private MSDS_Sing()
	{
		getDatiSchede();
	}
	
	public static MSDS_Sing getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new MSDS_Sing();
		
		return instance;
	}
	
	private void getDatiSchede()
	{
		al_schede_prod = new ArrayList<>();
		
		String s_path_sched_sic = "\\\\192.168.1.5\\Schede\\SCHEDE DI SICUREZZA\\";
		String s_path_sched_tec = "\\\\192.168.1.5\\Schede\\SCHEDE TECNICHE\\";
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, ap.tipo, ap2f.msds_versione, ap2f.msds_data "
				+ "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
				+ "WHERE ap.codice = ap2f.codice_prodotto "
				+ "AND ap2f.codice_fornitore = f.codice "
				+ "AND ap.uso = 't' "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap2f.attivo = 't' "
				+ "AND ap.codice != 'temp' "
				+ "ORDER BY ap.codice";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			for (TreeMap<String, String> ht : al_res)
			{
				ProdottoScheda ps = new ProdottoScheda();
				
				ps.setCodice(ht.get("ap.codice"));
				ps.setNome(ht.get("ap.nome"));
				ps.setFornitore(ht.get("f.nome"));
				ps.setTipo(ht.get("ap.tipo"));
				
				String msds_versione = ht.get("ap2f.msds_versione");
				String msds_data = ht.get("ap2f.msds_data");
				
				if (msds_versione != null && !msds_versione.trim().isEmpty())
				{
					ps.setVersione(msds_versione);
					ps.setData(msds_data, "yyyy-MM-dd");
				}
				
				if (!ps.getTipo().equals("colorante") && !ps.getTipo().equals("manutenzione") && !ps.getTipo().equals("generale"))
					ps.setTecnica(isSchedaPresente(ps.getFornitore(), ps.getNome(), s_path_sched_tec));
				
				ps.setSicurezza(isSchedaPresente(ps.getFornitore(), ps.getNome(), s_path_sched_sic));
				
				al_schede_prod.add(ps);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDatiSchede in MSDS_Sing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private boolean isSchedaPresente(String fornitore, String nome, String s_path)
	{
		return new File(s_path + fornitore + "\\" + nome + ".pdf").exists();
	}
	
	public ArrayList<ProdottoScheda> getSchede()
	{
		return al_schede_prod;
	}
}