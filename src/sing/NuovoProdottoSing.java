package sing;

import cucinacolorigestione.beans.Prodotto;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import sing.beans.AP_Codifica;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class NuovoProdottoSing
{
	private static NuovoProdottoSing instance = null;
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final ListaProdottiSing listaProdottiSing = ListaProdottiSing.getInstance();
	private final TreeMap<String, ArrayList<AP_Codifica>> tm_ap_codifica = new TreeMap<>();
	private final NetLogger netLogger = NetLogger.getInstance();
	private ArrayList<String> al_classi_chimiche = new ArrayList<>();
	private ArrayList<String> al_stati_fisici = new ArrayList<>();
	private ArrayList<String> al_processi_utilizzo = new ArrayList<>();
	private ArrayList<String> al_funzioni_icea = new ArrayList<>();
	
	private NuovoProdottoSing()
	{
		getDati();
		getDatiAPCodifica();
		
		Collections.sort(al_classi_chimiche);
		Collections.sort(al_stati_fisici);
		Collections.sort(al_processi_utilizzo);
		Collections.sort(al_funzioni_icea);
	}
	
	public static NuovoProdottoSing getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new NuovoProdottoSing();
		
		return instance;
	}
	
	private void getDati()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_classi_chimiche = "SELECT DISTINCT class_chimica "
					+ "FROM archivio_prodotti "
					+ "WHERE uso = 't' "
					+ "AND codice != '1' "
					+ "AND codice != 'temp' "
					+ "AND class_chimica IS NOT NULL ";
			String sql_stati_fisici = "SELECT DISTINCT stato_fisico "
					+ "FROM archivio_prodotti "
					+ "WHERE uso = 't' "
					+ "AND codice != '1' "
					+ "AND codice != 'temp' "
					+ "AND stato_fisico IS NOT NULL ";
			String sql_processi_utilizzo = "SELECT DISTINCT processo_utilizzo "
					+ "FROM archivio_prodotti "
					+ "WHERE uso = 't' "
					+ "AND codice != '1' "
					+ "AND codice != 'temp' "
					+ "AND processo_utilizzo IS NOT NULL ";
			String sql_funzioni_icea = "SELECT DISTINCT funzione_icea "
					+ "FROM archivio_prodotti "
					+ "WHERE uso = 't' "
					+ "AND codice != '1' "
					+ "AND codice != 'temp' "
					+ "AND funzione_icea IS NOT NULL ";
			ArrayList<TreeMap<String, String>> al_res_classe_chim = con.getResultAlTm(sql_classi_chimiche);
			ArrayList<TreeMap<String, String>> al_res_stato = con.getResultAlTm(sql_stati_fisici);
			ArrayList<TreeMap<String, String>> al_res_proc_uso = con.getResultAlTm(sql_processi_utilizzo);
			ArrayList<TreeMap<String, String>> al_res_icea = con.getResultAlTm(sql_funzioni_icea);
			
			con.close();
			
			al_classi_chimiche = composeAlFromQuery(al_res_classe_chim, "class_chimica");
			al_stati_fisici = composeAlFromQuery(al_res_stato, "stato_fisico");
			al_processi_utilizzo = composeAlFromQuery(al_res_proc_uso, "processo_utilizzo");
			al_funzioni_icea = composeAlFromQuery(al_res_icea, "funzione_icea");
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDati in NuovoProdottoSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
		}
	}
	
	private void getDatiAPCodifica()
	{
		String sql_select = "SELECT * " +
				"FROM archivio_prodotti_codifica";
		
		try
		{
		    ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
		    
		    con.close();
		    
		    if (al_res != null && !al_res.isEmpty())
		    	for (TreeMap<String, String> tm_res : al_res)
			    {
			    	String tipo = tm_res.get("tipo");
			        ArrayList<AP_Codifica> al_data = tm_ap_codifica.getOrDefault(tipo, new ArrayList<>());
			        AP_Codifica ap_codifica = new AP_Codifica();
			        
			        ap_codifica.setTipo(tipo);
			        ap_codifica.setClasse(tm_res.get("classe"));
			        ap_codifica.setClasseSpec(tm_res.get("classe_spec"));
			        
			        if (tm_res.get("codice_limite") != null)
			        	ap_codifica.setCodiceLimite(tm_res.get("codice_limite"));
			        
			        if (tm_res.get("codice_minimo") != null)
			        	ap_codifica.setCodiceMinimo(tm_res.get("codice_minimo"));
			        
			        al_data.add(ap_codifica);
			        tm_ap_codifica.put(tipo, al_data);
			    }
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDatiAPCodifica in NuovoProdottoSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
		}
	}
	
	public ArrayList<String> getListaTipiProd()
	{
		return new ArrayList<>(tm_ap_codifica.keySet());
	}
	
	public ArrayList<String> getClassiProd(String sel_tipo)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		for (AP_Codifica ap_codifica : tm_ap_codifica.getOrDefault(sel_tipo, new ArrayList<>()))
			if (!al_out.contains(ap_codifica.getClasse()))
				al_out.add(ap_codifica.getClasse());
		
		return al_out;
	}
	
	public ArrayList<String> getClassiSpecProd(String sel_tipo, String sel_classe)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		for (AP_Codifica ap_codifica : tm_ap_codifica.getOrDefault(sel_tipo, new ArrayList<>()))
			if (ap_codifica.getClasse().equals(sel_classe) && !al_out.contains(ap_codifica.getClasseSpec()))
				al_out.add(ap_codifica.getClasseSpec());
		
		return al_out;
	}
	
	private AP_Codifica getAPCodificaByClassiProd(String tipo, String classe, String classe_spec)
	{
		for (AP_Codifica ap_codifica : tm_ap_codifica.getOrDefault(tipo, new ArrayList<>()))
			if (ap_codifica.getClasse().equals(classe) && ap_codifica.getClasseSpec().equals(classe_spec))
				return ap_codifica;
		
		return null;
	}
	
	public String getNewCodiceProdottoFiltrato(String tipo, String classe, String classe_spec)
	{
		String start_codice = null;
		
		if (!tipo.equals("colorante"))
			start_codice = getInizialeCodice(tipo, classe, classe_spec);
		
		ArrayList<Prodotto> al_prodotti = listaProdottiSing.getListaProdottiFiltro(tipo, classe, classe_spec, start_codice);
		
		if (al_prodotti.isEmpty())
			return null;
		
		AP_Codifica ap_codifica = getAPCodificaByClassiProd(tipo, classe, classe_spec);
		String codice_prod = "";
		
		if (tipo.equals("colorante"))
		{
			codice_prod = Integer.toString(getMaxCodiceColorante(ap_codifica) + 1);
			
			while (listaProdottiSing.isProdottoPresente(codice_prod) && !isCodiceProdOk(codice_prod, ap_codifica))
				codice_prod = Integer.toString(Integer.parseInt(codice_prod) + 1);
			
			return codice_prod;
		}
		
		codice_prod = start_codice + (getMaxCodiceColorante(ap_codifica) + 1);
		
		while (listaProdottiSing.isProdottoPresente(codice_prod))
			codice_prod = start_codice + (Integer.parseInt(codice_prod.replace(start_codice, "")) + 1);
		
		return getCodiceProdottoCorretto(codice_prod, start_codice);
	}
	
	private String getCodiceProdottoCorretto(String codice_prod, String start_codice)
	{
		codice_prod = codice_prod.replace(start_codice, "");
		
		if (codice_prod.length() == 4)
			return start_codice + codice_prod;
		
		for (int i = 0; i <= 5 - codice_prod.length(); i++)
			codice_prod = "0" + codice_prod;
		
		return start_codice + codice_prod;
	}
	
	private boolean isCodiceProdOk(String codice_prod, AP_Codifica ap_codifica)
	{
		int cod_prod = Integer.parseInt(codice_prod);
		int limite_min = Integer.MIN_VALUE;
		int limite_max = Integer.MAX_VALUE;
		
		if (ap_codifica != null)
		{
			limite_min = Integer.parseInt(ap_codifica.getCodiceMinimo());
			limite_max = Integer.parseInt(ap_codifica.getCodiceLimite());
		}
		
		return cod_prod > limite_min && cod_prod <= limite_max;
	}
	
	private int getMaxCodiceColorante(AP_Codifica ap_codifica)
	{
		if (ap_codifica != null)
		{
			if (ap_codifica.getTipo().equals("colorante"))
				return Integer.parseInt(ap_codifica.getCodiceMinimo());
			
			return Integer.parseInt(ap_codifica.getCodiceMinimo().replace(ap_codifica.getCodiceLimite(), ""));
		}
		
		return -1;
	}
	
	private String getInizialeCodice(String tipo, String classe, String classe_spec)
	{
		for (AP_Codifica ap_codifica : tm_ap_codifica.getOrDefault(tipo, new ArrayList<>()))
			if (ap_codifica.getClasse().equals(classe) && ap_codifica.getClasseSpec().equals(classe_spec))
				return ap_codifica.getCodiceLimite();
		
		return "";
	}
	
	private ArrayList<String> composeAlFromQuery(ArrayList<TreeMap<String, String>> al_res, String key)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		for (TreeMap<String, String> tm : al_res)
			if (!al_out.contains(tm.get(key).trim()))
				al_out.add(tm.get(key).trim());
		
		return al_out;
	}
	
	public ArrayList<String> getListaClassiChimiche()
	{
		return al_classi_chimiche;
	}
	
	public ArrayList<String> getListaStatiFisici()
	{
		return al_stati_fisici;
	}
	
	public ArrayList<String> getListaProcessiUtilizzo()
	{
		return al_processi_utilizzo;
	}
	
	public ArrayList<String> getListaFunzioniICEA()
	{
		return al_funzioni_icea;
	}
	
	public Boolean isProdottoPresente(String codice, String nome, String codice_fornitore)
	{
		String sql_select = "SELECT ap.codice "
				+ "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f "
				+ "WHERE ap.codice = ap2f.codice_prodotto "
				+ "AND ap2f.codice_fornitore = '" + codice_fornitore + "' "
				+ "AND ap.uso = 't' "
				+ "AND (ap.codice = '" + codice + "' OR "
				+ "ap.nome = '" + nome + "')";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			return !al_res.isEmpty();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo isProdottoPresente in NuovoProdottoSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql_select);
			
			return null;
		}
	}
	
	public boolean insertProdotto(TreeMap<String, String> tm_ap, TreeMap<String, String> tm_ap2f, boolean isModifica)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_row_ap = new ArrayList<>();
			ArrayList<TreeMap<String, String>> al_row_ap2f = new ArrayList<>();
			String sql_select = "SELECT codice "
					+ "FROM archivio_prodotti "
					+ "WHERE codice = '" + tm_ap.get("codice") + "'";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			if (al_res.isEmpty())
			{
				al_row_ap.add(tm_ap);
				con.insertAl(al_row_ap, "archivio_prodotti");
			}
			
			al_row_ap2f.add(tm_ap2f);
			con.insertAl(al_row_ap2f, "archivio_prodotti2fornitore");
			
			con.close();
			if(!isModifica){
				updateProdottiCodifica(tm_ap.get("tipo"), tm_ap.get("classe"), tm_ap.get("classe_spec"), tm_ap.get("codice"));
			}
			
			return true;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo insertProdotto in NuovoProdottoSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, "");
			
			return false;
		}
	}
	
	private void updateProdottiCodifica(String tipo, String classe, String classe_spec, String codice_prod)
	{
		String sql_update = "UPDATE archivio_prodotti_codifica " +
				"SET codice_minimo = '" + codice_prod + "' " +
				"WHERE tipo = '" + tipo + "' " +
				"AND classe = '" + classe + "' " +
				"AND classe_spec = '" + classe_spec + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.update(sql_update);
			con.close();
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo updateProdottiCodifica in NuovoProdottoSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_update);
		}
	}
	
	public boolean updateProdotto(TreeMap<String, String> tm_ap, TreeMap<String, String> tm_ap2f, String codice_fornitore_old)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update_ap = "UPDATE archivio_prodotti " +
					"SET nome = " + getValoreCampo(tm_ap.get("nome")) + ", " +
					"tipo = " + getValoreCampo(tm_ap.get("tipo")) + ", " +
					"classe = " + getValoreCampo(tm_ap.get("classe")) + ", " +
					"classe_spec = " + getValoreCampo(tm_ap.get("classe_spec")) + ", " +
					"nome_comune = " + getValoreCampo(tm_ap.get("nome_comune")) + ", " +
					"color_index = " + getValoreCampo(tm_ap.get("color_index")) + ", " +
					"nome_color_index = " + getValoreCampo(tm_ap.get("nome_color_index")) + ", " +
					"class_chimica = " + getValoreCampo(tm_ap.get("class_chimica")) + ", " +
					"stato_fisico = " + getValoreCampo(tm_ap.get("stato_fisico")) + ", " +
					"utilizzo = " + getValoreCampo(tm_ap.get("utilizzo")) + ", " +
					"funzione = " + getValoreCampo(tm_ap.get("funzione")) + ", " +
					"processo_utilizzo = " + getValoreCampo(tm_ap.get("processo_utilizzo")) + ", " +
					"funzione_icea = " + getValoreCampo(tm_ap.get("funzione_icea")) + ", " +
					"note = " + getValoreCampo(tm_ap.get("note")) + ", " +
					"id_progr_cc = " + tm_ap.get("id_progr_cc") + " " +
					"WHERE codice = '" + tm_ap.get("codice") + "'";
 		
			con.update(sql_update_ap);
			
			String sql_update_ap2f = "UPDATE archivio_prodotti2fornitore " +
					"SET codice_fornitore = '" + tm_ap2f.get("codice_fornitore") + "' " +
					"WHERE codice_prodotto = '" + tm_ap.get("codice") + "' " +
					"AND codice_fornitore = '" + codice_fornitore_old + "'";
			
			con.update(sql_update_ap2f);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo updateProdotto in NuovoProdottoSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, "");
			
			return false;
		}
	}
	
	private String getValoreCampo(String valore)
	{
		if (valore == null || valore.trim().isEmpty())
			return "null";
		
		return "'" + valore.trim() + "'";
	}
	
	public boolean isSilosLibero(int num_silos)
	{
		for (Prodotto prodotto : listaProdottiSing.getListaProdottiArchivio())
			if (prodotto.getSilos() != null && prodotto.getSilos() == num_silos)
				return false;
		
		return true;
	}
	
	public TreeMap<String, String> getDatiProdottoModifica(String codice_prodotto, String codice_fornitore)
	{
		String sql_select = "SELECT ap.codice, ap.tipo, ap.classe, ap.classe_spec, ap.nome, ap2f.codice_fornitore, " +
				"ap.nome_comune, ap.stato_fisico, ap.class_chimica, ap.funzione, ap.funzione_icea, " +
				"ap.color_index, ap.utilizzo, ap.processo_utilizzo, ap.id_progr_cc, ap.nome_color_index, ap.note " +
				"FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f " +
				"WHERE ap.codice = ap2f.codice_prodotto " +
				"AND ap.codice = '" + codice_prodotto + "' " +
				"AND ap2f.codice_fornitore = '" + codice_fornitore + "'";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res == null || al_res.isEmpty())
				return null;
			
			return al_res.get(0);
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDatiProdottoModifica in NuovoProdottoSing");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return null;
		}
	}
}