package export_prodotti.generator;

import export_prodotti.beans.EXP_ExportType;
import export_prodotti.beans.EXP_GiacProdottoExcelProduzione;
import export_prodotti.beans.EXP_GiacProdottoStock;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.TreeMap;
import java.util.Vector;

/**
 * @author t.bernasconi
 */
public class EXP_GiacQuery
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final EXP_ExportType exportType;
	private final String tipo_export;
	private final NetLogger netLogger = NetLogger.getInstance();
	private String data = "";
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_mag = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_in = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_cc = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_uscite = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoExcelProduzione> tm_produzione = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoExcelProduzione> tm_gia_iniz = new TreeMap<>();
	
	public EXP_GiacQuery(EXP_ExportType exportType, String tipo_export)
	{
		this.exportType = exportType;
		this.tipo_export = tipo_export;
	}
	
	public void computeData(String data, String comparatore)
	{
		this.data = data;
		
		tm_dati_mag = new TreeMap<>();
		tm_dati_in = new TreeMap<>();
		tm_dati_cc = new TreeMap<>();
		tm_gia_iniz = new TreeMap<>();
		
		loadDatiGiacenzaIniziale(data);
		loadDatiProdottiMag();
		loadDatiProdottiIn(comparatore);
		loadDatiProdottiCC(comparatore);
		loadDatiUscite(comparatore);
	}
	
	public TreeMap<String, EXP_GiacProdottoStock> loadDatiProdottiInBetween(String data_inizio, String data_fine)
	{
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, pi.lotto, ap.tipo, ap.classe, SUM(pi.numero_lotti * pi.peso_lotto) "
				+ "FROM prodotti_in pi, archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
				+ "WHERE ap.codice = pi.codice_prodotto "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap.codice = ap2f.codice_prodotto AND ap2f.attivo = 't' "
				+ "AND ap2f.codice_fornitore = f.codice "
				+ "AND pi.codice_fornitore = f.codice "
				+ "AND data_arrivo >= '" + data_inizio + "' "
				+ "AND data_arrivo <= '" + data_fine + "' "
				+ "AND ap.codice != '1' ";
		
		if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
			sql_select += "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
		else if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
			sql_select += "AND ap.tipo NOT IN ('generale') ";
		
		if (tipo_export != null)
		{
			switch (tipo_export)
			{
				case "Coloranti":
					sql_select += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
					break;
				case "Prodotti":
					sql_select += "AND ap.tipo = 'prodotto' ";
					break;
				case "Manutenzione":
					sql_select += "AND ap.tipo = 'manutenzione' ";
					break;
				case "Coloranti e prodotti":
					sql_select += "AND ap.tipo IN ('colorante', 'ottico', 'prodotto') ";
					break;
				default:
					break;
			}
		}
		
		sql_select += "GROUP BY ap.codice, ap.nome, f.nome, pi.lotto, ap.tipo, ap.classe";
		
		try
		{
			TreeMap<String, EXP_GiacProdottoStock> tm_out = new TreeMap<>();
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			for (Hashtable<String, String> ht : v_res)
			{
				String codice = ht.get("ap.codice");
				String nome = ht.get("ap.nome");
				String fornitore = ht.get("f.nome");
				String lotto = ht.get("pi.lotto");
				String key = codice + ";" + lotto + ";" + fornitore;
				double qta = Double.parseDouble(ht.get("SUM(pi.numero_lotti * pi.peso_lotto)"));
				EXP_GiacProdottoStock p = tm_out.getOrDefault(key, new EXP_GiacProdottoStock());
				
				p.setCodice(codice);
				p.setNome(nome);
				p.setFornitore(fornitore);
				p.addLotto2Qta(lotto, qta);
				p.setTipo(ht.get("ap.tipo"));
				p.setClasse(ht.get("ap.classe"));
				
				tm_out.put(key, p);
			}
			
			return tm_out;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadDatiProdottiInBetween in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
			
			return null;
		}
	}
	
	private void loadDatiGiacenzaIniziale(String data_inizio)
	{
		String sql_select = "SELECT apgf.codice_prodotto, apgf.nome,  apgf.qta_giacenza " +
				"FROM archivio_prodotti_giacenze_fiscale apgf " +
				"WHERE apgf.codice_prodotto != '1' " +
				"AND apgf.data_giacenza_fiscale = '" + data_inizio + "' " +
			"GROUP BY apgf.codice_prodotto, apgf.nome, apgf.qta_giacenza ";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			for (Hashtable<String, String> ht : v_res)
			{
				String codice = ht.get("apgf.codice_prodotto");
				String nome = ht.get("apgf.nome");
				String key = codice ;
				double qta = Double.parseDouble(ht.get("apgf.qta_giacenza"));
				
				EXP_GiacProdottoExcelProduzione pep = new EXP_GiacProdottoExcelProduzione();
				
				pep.setCodice(codice);
				pep.setNome(nome);
				pep.setQta(qta);
				
				tm_gia_iniz.put(key, pep);
				
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadDatiProdottiMag in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadDatiProdottiMag()
	{
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, pm.lotto, ap.tipo, ap.classe, SUM(pm.numero_lotti * pm.peso_lotto) "
				+ "FROM prodotti_magazzino pm, archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
				+ "WHERE ap.codice = pm.codice_prodotto "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap.codice = ap2f.codice_prodotto AND ap2f.attivo = 't' "
				+ "AND ap2f.codice_fornitore = f.codice "
				+ "AND pm.codice_fornitore = f.codice "
				+ "AND ap.codice != '1' ";
		
		if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
			sql_select += "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
		else if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
			sql_select += "AND ap.tipo NOT IN ('generale') ";
		
		if (tipo_export != null)
		{
			switch (tipo_export)
			{
				case "Coloranti":
					sql_select += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
					break;
				case "Prodotti":
					sql_select += "AND ap.tipo = 'prodotto' ";
					break;
				case "Manutenzione":
					sql_select += "AND ap.tipo = 'manutenzione' ";
					break;
				case "Coloranti e prodotti":
					sql_select += "AND ap.tipo IN ('colorante', 'ottico', 'prodotto') ";
					break;
				default:
					break;
			}
		}
		
		sql_select += "GROUP BY ap.codice, ap.nome, f.nome, pm.lotto, ap.tipo, ap.classe";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			for (Hashtable<String, String> ht : v_res)
			{
				String codice = ht.get("ap.codice");
				String nome = ht.get("ap.nome");
				String fornitore = ht.get("f.nome");
				String lotto = ht.get("pm.lotto");
				String key = codice + ";" + fornitore;
				double qta = Double.parseDouble(ht.get("SUM(pm.numero_lotti * pm.peso_lotto)"));
				EXP_GiacProdottoStock p = tm_dati_mag.getOrDefault(key, new EXP_GiacProdottoStock());
				
				p.setCodice(codice);
				p.setNome(nome);
				p.setFornitore(fornitore);
				p.addLotto2Qta(lotto, qta);
				p.setTipo(ht.get("ap.tipo"));
				p.setClasse(ht.get("ap.classe"));
				
				tm_dati_mag.put(key, p);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadDatiProdottiMag in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	public void loadDatiUsoPeriodo(String data_inizio, String data_fine)
	{
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, pm.lotto, ap.tipo, ap.classe, SUM(pm.peso_lotto) "
				+ "FROM prodotti_uso_cc pm, archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
				+ "WHERE ap.codice = pm.id_prodotto "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap.codice = ap2f.codice_prodotto AND ap2f.attivo = 't' "
				+ "AND ap2f.codice_fornitore = f.codice "
				+ "AND pm.codice_fornitore = f.codice "
				+ "AND ap.codice != '1' "
				+ "AND ((pm.data_inserimento <= '" + data_fine + " 23:59:59' "
				+ "AND pm.data_inserimento >= '" + data_inizio + " 00:00:00') "
				+ "OR (pm.data_fine <= '" + data_fine + " 23:59:59' "
				+ "AND pm.data_fine >= '" + data_inizio + " 00:00:00') "
				+ "OR (pm.data_inserimento <= '" + data_inizio + " 00:00:00' "
				+ "AND (pm.data_fine >= '" + data_fine + " 23:59:59' "
				+ "OR pm.data_fine IS NULL))) ";
		
		if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
			sql_select += "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
		else if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
			sql_select += "AND ap.tipo NOT IN ('generale') ";
		
		if (tipo_export != null)
		{
			switch (tipo_export)
			{
				case "Coloranti":
					sql_select += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
					break;
				case "Prodotti":
					sql_select += "AND ap.tipo = 'prodotto' ";
					break;
				case "Manutenzione":
					sql_select += "AND ap.tipo = 'manutenzione' ";
					break;
				case "Coloranti e prodotti":
					sql_select += "AND ap.tipo IN ('colorante', 'ottico', 'prodotto') ";
					break;
				default:
					break;
			}
		}
		
		sql_select += "GROUP BY ap.codice, ap.nome, f.nome, pm.lotto, ap.tipo, ap.classe";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			for (Hashtable<String, String> ht : v_res)
			{
				String codice = ht.get("ap.codice");
				String nome = ht.get("ap.nome");
				String fornitore = ht.get("f.nome");
				String lotto = ht.get("pm.lotto");
				String key = codice + ";" + fornitore;
				int qta = 0;
				EXP_GiacProdottoStock p = tm_dati_mag.getOrDefault(key, new EXP_GiacProdottoStock());
				
				p.setCodice(codice);
				p.setNome(nome);
				p.setFornitore(fornitore);
				p.addLotto2Qta(lotto, qta);
				p.setTipo(ht.get("ap.tipo"));
				p.setClasse(ht.get("ap.classe"));
				
				tm_dati_mag.put(key, p);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadDatiUsoPeriodo in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadDatiProdottiIn(String comparatore)
	{
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, pi.lotto, ap.tipo, ap.classe, SUM(pi.numero_lotti * pi.peso_lotto) "
				+ "FROM prodotti_in pi, archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
				+ "WHERE ap.codice = pi.codice_prodotto "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap.codice = ap2f.codice_prodotto AND ap2f.attivo = 't' "
				+ "AND ap2f.codice_fornitore = f.codice "
				+ "AND pi.codice_fornitore = f.codice "
				+ "AND ap.codice != '1' "
				+ "AND data_arrivo " + comparatore + " '" + data + "' ";
		
		if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
			sql_select += "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
		else if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
			sql_select += "AND ap.tipo NOT IN ('generale') ";
		
		if (tipo_export != null)
		{
			switch (tipo_export)
			{
				case "Coloranti":
					sql_select += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
					break;
				case "Prodotti":
					sql_select += "AND ap.tipo = 'prodotto' ";
					break;
				case "Manutenzione":
					sql_select += "AND ap.tipo = 'manutenzione' ";
					break;
				case "Coloranti e prodotti":
					sql_select += "AND ap.tipo IN ('colorante', 'ottico', 'prodotto') ";
					break;
				default:
					break;
			}
		}
		
		sql_select += "GROUP BY ap.codice, ap.nome, f.nome, pi.lotto, ap.tipo, ap.classe";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			for (Hashtable<String, String> ht : v_res)
			{
				String codice = ht.get("ap.codice");
				String nome = ht.get("ap.nome");
				String fornitore = ht.get("f.nome");
				String lotto = ht.get("pi.lotto");
				String key = codice + ";" + fornitore;
				double qta = Double.parseDouble(ht.get("SUM(pi.numero_lotti * pi.peso_lotto)"));
				EXP_GiacProdottoStock p = tm_dati_in.getOrDefault(key, new EXP_GiacProdottoStock());
				
				p.setCodice(codice);
				p.setNome(nome);
				p.setFornitore(fornitore);
				p.addLotto2Qta(lotto, qta);
				p.setTipo(ht.get("ap.tipo"));
				p.setClasse(ht.get("ap.classe"));
				
				tm_dati_in.put(key, p);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadDatiProdottiIn in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadDatiProdottiCC(String comparatore)
	{
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, pi.lotto, ap.tipo, ap.classe, SUM(pi.peso_lotto) "
				+ "FROM prodotti_uso_cc pi, archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
				+ "WHERE ap.codice = pi.id_prodotto "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap.codice = ap2f.codice_prodotto AND ap2f.attivo = 't' "
				+ "AND ap2f.codice_fornitore = f.codice "
				+ "AND pi.codice_fornitore = f.codice "
				+ "AND ap.codice != '1' "
				+ "AND pi.data_inserimento " + comparatore + " '" + data + "' ";
		
		if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
			sql_select += "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
		else if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
			sql_select += "AND ap.tipo NOT IN ('generale') ";
		
		if (tipo_export != null)
		{
			switch (tipo_export)
			{
				case "Coloranti":
					sql_select += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
					break;
				case "Prodotti":
					sql_select += "AND ap.tipo = 'prodotto' ";
					break;
				case "Manutenzione":
					sql_select += "AND ap.tipo = 'manutenzione' ";
					break;
				case "Coloranti e prodotti":
					sql_select += "AND ap.tipo IN ('colorante', 'ottico', 'prodotto') ";
					break;
				default:
					break;
			}
		}
		
		sql_select += "GROUP BY ap.codice, ap.nome, f.nome, pi.lotto, ap.tipo, ap.classe";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			for (Hashtable<String, String> ht : v_res)
			{
				String codice = ht.get("ap.codice");
				String nome = ht.get("ap.nome");
				String fornitore = ht.get("f.nome");
				String lotto = ht.get("pi.lotto");
				String key = codice + ";" + fornitore;
				double qta = Double.parseDouble(ht.get("SUM(pi.peso_lotto)"));
				EXP_GiacProdottoStock p = tm_dati_cc.getOrDefault(key, new EXP_GiacProdottoStock());
				
				p.setCodice(codice);
				p.setNome(nome);
				p.setFornitore(fornitore);
				p.addLotto2Qta(lotto, qta);
				p.setTipo(ht.get("ap.tipo"));
				p.setClasse(ht.get("ap.classe"));
				
				tm_dati_cc.put(key, p);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadDatiProdottiCC in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	private void loadDatiUscite(String comparatore)
	{
		String sql_select = "SELECT ap.nome, po.codice_prodotto, f.nome, po.lotto, ap.tipo, ap.classe, SUM(po.peso) "
				+ "FROM prodotti_out po, fornitore f, archivio_prodotti2fornitore ap2f, archivio_prodotti ap "
				+ "WHERE po.codice_fornitore = f.codice "
				+ "AND po.codice_prodotto = ap2f.codice_prodotto "
				+ "AND ap2f.codice_fornitore = f.codice "
				// MG  archivio_prodotti2fornitore   
				+ "AND ap.codice = ap2f.codice_prodotto AND ap2f.attivo = 't' "
				+ "AND ap.codice = po.codice_prodotto "
				+ "AND po.data_uscita " + comparatore + " '" + data + "' ";
		
		if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
			sql_select += "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
		else if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
			sql_select += "AND ap.tipo NOT IN ('generale') ";
		
		if (tipo_export != null)
		{
			switch (tipo_export)
			{
				case "Coloranti":
					sql_select += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
					break;
				case "Prodotti":
					sql_select += "AND ap.tipo = 'prodotto' ";
					break;
				case "Manutenzione":
					sql_select += "AND ap.tipo = 'manutenzione' ";
					break;
				case "Coloranti e prodotti":
					sql_select += "AND ap.tipo IN ('colorante', 'ottico', 'prodotto') ";
					break;
				default:
					break;
			}
		}
		
		sql_select += "GROUP BY ap.nome, po.codice_prodotto, f.nome, po.lotto, ap.tipo, ap.classe";
		
		try
		{
			tm_uscite = new TreeMap<>();
			
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> al_res = con.getResult(sql_select);
			
			con.close();
			
			for (Hashtable<String, String> tm : al_res)
			{
				String codice = tm.get("po.codice_prodotto");
				String nome = tm.get("ap.nome");
				String fornitore = tm.get("f.nome");
				String lotto = tm.get("po.lotto");
				String key = codice + ";" + fornitore;
				double qta = Double.parseDouble(tm.get("SUM(po.peso)"));
				EXP_GiacProdottoStock p = tm_uscite.getOrDefault(key, new EXP_GiacProdottoStock());
				
				p.setCodice(codice);
				p.setNome(nome);
				p.setFornitore(fornitore);
				p.addLotto2Qta(lotto, qta);
				p.setTipo(tm.get("ap.tipo"));
				p.setClasse(tm.get("ap.classe"));
				
				tm_uscite.put(key, p);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadDatiUscite in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	public void loadQtaInProduzione(String data_c)
	{
		tm_produzione = new TreeMap<>();
		
		String sql_select = "SELECT DISTINCT pg.codice_prodotto, pg.qta, f.nome, pcc.lotto " +
				"FROM prodotti_giacenza_new pg, archivio_prodotti2fornitore ap2f, fornitore f, prodotti_uso_cc pcc, " +
				"archivio_prodotti ap " +
				"WHERE pg.codice_prodotto = ap2f.codice_prodotto "+
				"AND ap2f.codice_fornitore = f.codice " +
				"AND pcc.id_prodotto = pg.codice_prodotto " +
				"AND pcc.id_prodotto = ap2f.codice_prodotto " +
				"AND pcc.codice_fornitore = ap2f.codice_fornitore " +
				"AND ap.codice = pg.codice_prodotto " +
				// MG  archivio_prodotti2fornitore   
				"AND ap.codice = ap2f.codice_prodotto AND ap2f.attivo = 't' " +
				"AND pcc.id_prodotto = ap.codice " +
				"AND pg.data_giacenza = '" + data_c + "' " +
				"AND pcc.data_inserimento <= '" + data_c + "' " +
				"AND (pcc.data_fine >= '" + data_c + "' OR pcc.data_fine IS NULL) " +
				"AND pg.lotto = pcc.lotto ";
		
		if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
			sql_select += "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
		else if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
			sql_select += "AND ap.tipo NOT IN ('generale') ";
		
		if (tipo_export != null)
		{
			switch (tipo_export)
			{
				case "Coloranti":
					sql_select += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
					break;
				case "Prodotti":
					sql_select += "AND ap.tipo = 'prodotto' ";
					break;
				case "Manutenzione":
					sql_select += "AND ap.tipo = 'manutenzione' ";
					break;
				case "Coloranti e prodotti":
					sql_select += "AND ap.tipo IN ('colorante', 'ottico', 'prodotto') ";
					break;
				default:
					break;
			}
		}
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
				{
					String codice_prodotto = tm_res.get("pg.codice_prodotto");
					double qta = Double.parseDouble(tm_res.get("pg.qta"));
					String fornitore = tm_res.get("f.nome");
					String lotto = tm_res.get("pcc.lotto");
					String key = codice_prodotto + ";" + lotto + ";" + fornitore;
					EXP_GiacProdottoExcelProduzione pep = new EXP_GiacProdottoExcelProduzione();
					
					pep.setCodice(codice_prodotto);
					pep.setQta(qta);
					
					tm_produzione.put(key, pep);
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo loadQtaInProduzione in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
		}
	}
	
	public Double getQtaAperta(String codice, String fornitore, String data_start, String data_end)
	{
		String sql_select = "SELECT SUM(peso_lotto) " +
				"FROM prodotti_uso_cc " +
				"WHERE id_prodotto = '" + codice + "' " +
				"AND codice_fornitore = '" + fornitore + "' " +
				"AND data_inserimento >= '" + data_start + " 00:00:00' " +
				"AND data_inserimento <= '" + data_end + " 23:59:59'";
		Vector<String> v_par = new Vector<>();
		
		v_par.add("somma");
		
		try
		{
		    ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select, v_par);
		    
		    con.close();
		    
		    if (v_res != null && !v_res.isEmpty())
		    	if (v_res.get(0).get("somma") != null)
		    	    return Double.parseDouble(v_res.get(0).get("somma"));
		    
		    return null;
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getQtaAperta in EXP_GiacQuery");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
		    
		    return null;
		}
	}
	
	public TreeMap<String, EXP_GiacProdottoStock> getDatiProdottiMagazzino()
	{
		return tm_dati_mag;
	}
	
	public TreeMap<String, EXP_GiacProdottoStock> getDatiProdottiArrivi()
	{
		return tm_dati_in;
	}
	
	public TreeMap<String, EXP_GiacProdottoStock> getDatiProdottiUso()
	{
		return tm_dati_cc;
	}
	
	public TreeMap<String, EXP_GiacProdottoExcelProduzione> getDatiInProduzione()
	{
		return tm_produzione;
	}
	
	public TreeMap<String, EXP_GiacProdottoStock> getDatiUscite()
	{
		return tm_uscite;
	}
	
	public TreeMap<String, EXP_GiacProdottoExcelProduzione> getGiacenzaIniziale()
	{
		return tm_gia_iniz;
	}
}