package export_prodotti;

import device.utils.CustomLogger;
import export_prodotti.beans.EXP_Prodotto;
import export_prodotti.beans.EXP_Prodotto2RepartoPerc;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EXP_CostoColoranti
{
	private final Metodi met = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final HashMap<String, EXP_Prodotto> hm_prodotti = new HashMap<>();
	private final HashMap<String, Double> hm_prodotti_somma = new HashMap<>();
	private final HashMap<String, EXP_Prodotto2RepartoPerc> hm_prodottoPerc2reparto = new HashMap<>();
	private final HashMap<String, Hashtable<String, Double>> hm_totale2classe = new HashMap<>();
	private final ArrayList<String> al_classi_show = new ArrayList<>();
	private final TreeMap<String, Integer> tm_class2row = new TreeMap<>();
	private String data_inizio = "";
	private String data_fine = "";
	
	public EXP_CostoColoranti(String data_inizio, String data_fine)
	{
		this.data_inizio = data_inizio;
		this.data_fine = data_fine;
		
		al_classi_show.add("diretto");
		al_classi_show.add("acido");
		al_classi_show.add("reattivo");
		al_classi_show.add("disp pes");
		al_classi_show.add("disp ace");
		al_classi_show.add("ottico");
		al_classi_show.add("finix");
		al_classi_show.add("base");
		al_classi_show.add("tintoria");
		
		tm_class2row.put("Tintoria", 4);
		tm_class2row.put("Base", 5);
		tm_class2row.put("Diretti", 7);
		tm_class2row.put("Acidi", 8);
		tm_class2row.put("Reattivi", 9);
		tm_class2row.put("Disp pes", 10);
		tm_class2row.put("Disp ace", 11);
		tm_class2row.put("Ottici", 12);
		tm_class2row.put("Finix", 14);
	}
	
	public void run()
	{
		getDatiProdotti2Lotto();
		getDatiProdottiIn();
		getPrezzoOrdine();
		composeHmProdottiPrezziSomma();
		
		getPerc2Reparto();
		calcolaPerc2Reparto();
		calcolaCosto2Reparto();
		calcolaTotale2Classe();
		
		createExcel();
	}
	
	private void getDatiProdotti2Lotto()
	{
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, pcc.lotto, ap.classe_spec, ap.tipo, SUM(pcc.peso_lotto) "
				+ "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, prodotti_uso_cc pcc, fornitore f "
				+ "WHERE ap.codice = ap2f.codice_prodotto "
				+ "AND pcc.id_prodotto = ap2f.codice_prodotto "
				+ "AND pcc.codice_fornitore = ap2f.codice_fornitore "
				+ "AND pcc.codice_fornitore = f.codice "
				+ "AND ap2f.codice_fornitore = f.codice "
				+ "AND ap.codice = pcc.id_prodotto "
				+ "AND pcc.data_inserimento >= '" + data_inizio + " 00:00:00' "
				+ "AND pcc.data_inserimento <= '" + data_fine + " 23:59:59' "
				+ "AND ap.tipo IN ('prodotto', 'colorante', 'ottico') "
				+ "GROUP BY ap.codice, ap.nome, f.nome, pcc.lotto, ap.classe_spec, ap.tipo "
				+ "ORDER BY ap.codice, ap.nome, f.nome, pcc.lotto";
		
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
				String lotto = ht.get("pcc.lotto");
				String classe_spec = ht.get("ap.classe_spec");
				double peso_lotto = met.approssimaDouble(
						Double.parseDouble(ht.get("SUM(pcc.peso_lotto)").replace(",", ".")), 2);
				String map_key = codice + ";" + lotto + ";" + fornitore;
				EXP_Prodotto p = new EXP_Prodotto();
				
				p.setCodice(codice);
				p.setNome(nome);
				p.setFornitore(fornitore);
				p.setLotto(lotto);
				p.setSommaQtaLotto(peso_lotto);
				p.setClasseSpec(classe_spec);
				p.setTipo(ht.get("ap.tipo"));
				
				hm_prodotti.put(map_key, p);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getDatiProdotti2Lotto in EXP_CostoColoranti");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,sql_select);
		}
	}
	
	private void getDatiProdottiIn()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			for (Map.Entry<String, EXP_Prodotto> entry : hm_prodotti.entrySet())
			{
				EXP_Prodotto p = entry.getValue();
				String lotto = p.getLotto();
				String codice = p.getCodice();
				String sql_select = "SELECT pi.data_arrivo_bolla "
						+ "FROM prodotti_in pi, fornitore f "
						+ "WHERE pi.codice_fornitore = f.codice "
						+ "AND pi.codice_prodotto = '" + codice + "' "
						+ "AND f.nome = '" + p.getFornitore() + "' "
						+ "AND pi.lotto = '" + lotto + "'";
				ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
				
				for (TreeMap<String, String> tm_res : al_res)
					p.addDataBolla(tm_res.get("pi.data_arrivo_bolla"));
				
				hm_prodotti.replace(entry.getKey(), p);
			}
			
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getDatiProdottiIn in EXP_CostoColoranti");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private void getPrezzoOrdine()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			for (Map.Entry<String, EXP_Prodotto> entry : hm_prodotti.entrySet())
			{
				EXP_Prodotto p = entry.getValue();
				String codice = p.getCodice();
				HashMap<String, Double> hm_data_bolla = p.getHmDataBolla2Prezzo();
				
				for (Map.Entry<String, Double> entry_dbolla : hm_data_bolla.entrySet())
				{
					String s_data = entry_dbolla.getKey();
					String sql_select = "SELECT ap.prezzo "
							+ "FROM archivio_prezzi ap, fornitore f "
							+ "WHERE ap.codice_fornitore = f.codice "
							+ "AND ap.codice = '" + codice + "' "
							+ "AND ap.data <= '" + s_data + "' "
							+ "AND f.nome = '" + p.getFornitore() + "' "
							+ "ORDER BY ap.data DESC";
					ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
					
					if (!al_res.isEmpty())
						p.setPrezzoDataBolla(s_data, Double.parseDouble(al_res.get(0).get("ap.prezzo")));
				}
				
				hm_prodotti.replace(entry.getKey(), p);
			}
			
			con.close();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getPrezzoOrdine in EXP_CostoColoranti");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private void composeHmProdottiPrezziSomma()
	{
		for (Map.Entry<String, EXP_Prodotto> entry : hm_prodotti.entrySet())
		{
			EXP_Prodotto p = entry.getValue();
			String key = p.getCodice();
			double costo = p.getPrezzo();
			
			if (hm_prodotti_somma.containsKey(key))
			{
				double d = hm_prodotti_somma.get(key);
				
				d += costo;
				hm_prodotti_somma.replace(key, met.approssimaDouble(d, 2));
			}
			else
				hm_prodotti_somma.put(key, met.approssimaDouble(costo, 2));
		}
	}
	
	private String getData6()
	{
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Calendar c = Calendar.getInstance();
		
		try
		{
			c.setTime(sdf.parse(data_fine));
			
			c.set(Calendar.MONTH, c.get(Calendar.MONTH) - 6);
			
			return sdf.format(c.getTime());
		}
		catch (ParseException ex)
		{
			return null;
		}
	}
	
	private void getPerc2Reparto()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT l.reparto, t.prodotto_codice, SUM(t.qta) "
					+ "FROM lavorazione_tintura l, tint2prod_3 t "
					+ "WHERE t.tintura_numero = l.id_tintura "
					+ "AND l.data_pesatura_ricetta >= '" + getData6() + "' "
					+ "GROUP BY l.reparto, t.prodotto_codice ";
			
			String sql_select_aus_jet = "SELECT l.reparto, t.prodotto_codice, SUM(t.qta) "
					+ "FROM lavorazione_tintura l, tint2prod_aus t "
					+ "WHERE t.tintura_numero = l.id_tintura "
					+ "AND l.data_pesatura_ricetta >= '" + getData6() + "' "
					+ "GROUP BY l.reparto, t.prodotto_codice ";
			
			String sql_select_tot = sql_select + " UNION " + sql_select_aus_jet;
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select_tot);
			
			con.close();
			
			for (Hashtable<String, String> ht : v_res)
			{
				String reparto = ht.get("l.reparto");
				String codice_prodotto = ht.get("t.prodotto_codice");
				double d_qta = met.approssimaDouble(
						Double.parseDouble(ht.get("SUM(t.qta)").replace(",", ".")), 2);
				EXP_Prodotto2RepartoPerc p2rp = hm_prodottoPerc2reparto.getOrDefault(codice_prodotto, new EXP_Prodotto2RepartoPerc());
				
				switch (reparto)
				{
					case "jet":
						p2rp.setTotAbb(d_qta);
						break;
					case "fs":
						p2rp.setTotFs(d_qta);
						break;
					case "jigger":
						p2rp.setTotFodera(d_qta);
						break;
					default:
						break;
				}
				
				p2rp.setCodice(codice_prodotto);
				p2rp.setClasseSpec(getClasseSpecByCodice(codice_prodotto));
				
				if (hm_prodottoPerc2reparto.containsKey(codice_prodotto))
					hm_prodottoPerc2reparto.replace(codice_prodotto, p2rp);
				else
					hm_prodottoPerc2reparto.put(codice_prodotto, p2rp);
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getPerc2Reparto in EXP_CostoColoranti");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private String getClasseSpecByCodice(String codice)
	{
		for (Map.Entry<String, EXP_Prodotto> entry : hm_prodotti.entrySet())
			if (entry.getKey().split(";")[0].equals(codice))
				return entry.getValue().getClasseSpec();
		
		return null;
	}
	
	private void calcolaPerc2Reparto()
	{
		for (Map.Entry<String, EXP_Prodotto2RepartoPerc> entry : hm_prodottoPerc2reparto.entrySet())
		{
			EXP_Prodotto2RepartoPerc p2rp = entry.getValue();
			double d_tot_abb = p2rp.getTotAbb();
			double d_tot_fs = p2rp.getTotFs();
			double d_tot_fodera = p2rp.getTotFodera();
			double d_tot = d_tot_abb + d_tot_fodera + d_tot_fs;
			double d_perc_abb = 0d;
			double d_perc_fs = 0d;
			double d_perc_fodera = 0d;
			
			if (d_tot_abb != 0d)
				d_perc_abb = met.approssimaDouble((d_tot_abb / d_tot) * 100, 2);
			
			if (d_tot_fs != 0d)
				d_perc_fs = met.approssimaDouble((d_tot_fs / d_tot) * 100, 2);
			
			if (d_tot_fodera != 0d)
				d_perc_fodera = met.approssimaDouble((d_tot_fodera / d_tot) * 100, 2);
			
			p2rp.setFsPerc(d_perc_fs);
			p2rp.setFoderaPerc(d_perc_fodera);
			p2rp.setAbbPerc(d_perc_abb);
			
			hm_prodottoPerc2reparto.replace(entry.getKey(), p2rp);
		}
	}
	
	private void calcolaCosto2Reparto()
	{
		for (Map.Entry<String, Double> entry : hm_prodotti_somma.entrySet())
		{
			EXP_Prodotto2RepartoPerc p2rp = hm_prodottoPerc2reparto.get(entry.getKey());
			
			if (p2rp != null)
			{
				double d_costo_tot = entry.getValue();
				double d_perc_abb = p2rp.getAbbPerc();
				double d_perc_fs = p2rp.getFsPerc();
				double d_perc_fodera = p2rp.getFoderaPerc();
				double d_costo_abb = 0d;
				double d_costo_fs = 0d;
				double d_costo_fodera = 0d;
				
				if (d_perc_abb != 0d)
					d_costo_abb = met.approssimaDouble((d_perc_abb / 100) * d_costo_tot, 2);
				
				if (d_perc_fs != 0d)
					d_costo_fs = met.approssimaDouble((d_perc_fs / 100) * d_costo_tot, 2);
				
				if (d_perc_fodera != 0d)
					d_costo_fodera = met.approssimaDouble((d_perc_fodera / 100) * d_costo_tot, 2);
				
				p2rp.setTotAbb(d_costo_abb);
				p2rp.setTotFodera(d_costo_fodera);
				p2rp.setTotFs(d_costo_fs);
				
				for (Map.Entry<String, EXP_Prodotto> entry_p : hm_prodotti.entrySet())
					if (entry_p.getKey().split(";")[0].equals(entry.getKey()))
					{
						EXP_Prodotto e = entry_p.getValue();
						String tipo = e.getTipo();
						p2rp.setTipo(tipo);
						
						break;
					}
				
				hm_prodottoPerc2reparto.replace(entry.getKey(), p2rp);
			}
			else
			{
				p2rp = new EXP_Prodotto2RepartoPerc();
				EXP_Prodotto prodotto = null;
				
				for (Map.Entry<String, EXP_Prodotto> entry_p : hm_prodotti.entrySet())
					if (entry_p.getKey().split(";")[0].equals(entry.getKey()))
					{
						prodotto = entry_p.getValue();
						
						break;
					}
				
				if (prodotto != null)
				{
					p2rp.setCodice(prodotto.getCodice());
					p2rp.setTipo(prodotto.getTipo());
					p2rp.setClasseSpec(prodotto.getClasseSpec());
					p2rp.setFsPerc(0);
					
					if (prodotto.getCodice().startsWith("F"))
					{
						String sql_select = "SELECT dpa_finix_auto "
								+ "FROM archivio_prodotti "
								+ "WHERE codice = '" + prodotto.getCodice() + "'";
						
						try
						{
							ConnessionePG con = new ConnessionePG(dbTifas);
							ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
							
							con.close();
							
							String auto = al_res.get(0).get("dpa_finix_auto");
							
							if (auto.equals("t"))
							{
								p2rp.setAbbPerc(0);
								p2rp.setFoderaPerc(100);
							}
							else
							{
								p2rp.setAbbPerc(20);
								p2rp.setFoderaPerc(80);
							}
						}
						catch (SQLException ex)
						{
							ex.printStackTrace();
							CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo calcolaCosto2Reparto in EXP_CostoColoranti");
							CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,sql_select);
						}
					}
					else
					{
						p2rp.setAbbPerc(50);
						p2rp.setFoderaPerc(50);
					}
					
					double d_costo_tot = entry.getValue();
					double d_perc_abb = p2rp.getAbbPerc();
					double d_perc_fodera = p2rp.getFoderaPerc();
					double d_costo_abb = met.approssimaDouble((d_perc_abb / 100) * d_costo_tot, 2);
					double d_costo_fodera = met.approssimaDouble((d_perc_fodera / 100) * d_costo_tot, 2);
					
					p2rp.setTotAbb(d_costo_abb);
					p2rp.setTotFodera(d_costo_fodera);
					
					if (!hm_prodottoPerc2reparto.containsKey(entry.getKey()))
						hm_prodottoPerc2reparto.put(entry.getKey(), p2rp);
					else
						hm_prodottoPerc2reparto.replace(entry.getKey(), p2rp);
				}
			}
		}
	}
	
	private void calcolaTotale2Classe()
	{
		for (Map.Entry<String, EXP_Prodotto2RepartoPerc> entry : hm_prodottoPerc2reparto.entrySet())
		{
			EXP_Prodotto2RepartoPerc p2rp = entry.getValue();
			String key = p2rp.getClasseSpec();
			Hashtable<String, Double> ht = hm_totale2classe.getOrDefault(key, null);
			double d_abb = p2rp.getTotAbb();
			double d_fs = p2rp.getTotFs();
			double d_fodera = p2rp.getTotFodera();
			
			if (ht != null)
			{
				ht.replace("fs", ht.get("fs") + d_fs);
				ht.replace("abb", ht.get("abb") + d_abb);
				ht.replace("fodera", ht.get("fodera") + d_fodera);
				
				hm_totale2classe.replace(p2rp.getClasseSpec(), ht);
			}
			else
			{
				ht = new Hashtable<>();
				
				ht.put("fs", d_fs);
				ht.put("abb", d_abb);
				ht.put("fodera", d_fodera);
				
				hm_totale2classe.put(p2rp.getClasseSpec(), ht);
			}
		}
	}
	
	private void creaIntestazione(XSSFWorkbook wb, XSSFSheet sheet)
	{
		XSSFCellStyle cs_intest_val = createCellStyleIntestazione(wb);
		XSSFCellStyle cs_data = createCellStyleData(wb);
		XSSFRow row = sheet.createRow(0);
		XSSFCell cell_intest = row.createCell(0);
		
		cell_intest.setCellValue("Export dal " +
				LocalDate.parse(data_inizio, DateTimeFormatter.ofPattern("yyyy-MM-dd")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
				" al " + LocalDate.parse(data_fine, DateTimeFormatter.ofPattern("yyyy-MM-dd")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		cell_intest.setCellStyle(cs_data);
		
		row = sheet.createRow(2);
		
		XSSFCell cell_classe = row.createCell(0);
		XSSFCell cell_jet = row.createCell(1);
		XSSFCell cell_jigger = row.createCell(2);
		XSSFCell cell_fs = row.createCell(3);
		XSSFCell cell_totale = row.createCell(4);
		
		cell_classe.setCellValue("Classe colorante");
		cell_jet.setCellValue("JET");
		cell_jigger.setCellValue("JIGGER");
		cell_fs.setCellValue("FS");
		cell_totale.setCellValue("TOTALE");
		
		cell_classe.setCellStyle(cs_intest_val);
		cell_jet.setCellStyle(cs_intest_val);
		cell_jigger.setCellStyle(cs_intest_val);
		cell_fs.setCellStyle(cs_intest_val);
		cell_totale.setCellStyle(cs_intest_val);
		
		row.setHeightInPoints(25f);
		
		row = sheet.createRow(3);
		
		cell_classe = row.createCell(0);
		cell_jet = row.createCell(1);
		cell_jigger = row.createCell(2);
		cell_fs = row.createCell(3);
		cell_totale = row.createCell(4);
		
		cell_jet.setCellValue("€");
		cell_jigger.setCellValue("€");
		cell_fs.setCellValue("€");
		cell_totale.setCellValue("€");
		
		cell_classe.setCellStyle(cs_intest_val);
		cell_jet.setCellStyle(cs_intest_val);
		cell_jigger.setCellStyle(cs_intest_val);
		cell_fs.setCellStyle(cs_intest_val);
		cell_totale.setCellStyle(cs_intest_val);
		
		row.setHeightInPoints(25f);
		
		sheet.addMergedRegion(new CellRangeAddress(2, 3, 0, 0));
	}
	
	private void creaFoglioEuro(XSSFWorkbook wb, XSSFSheet sheet)
	{
		short row_heigh = 500;
		XSSFCellStyle cs_dati = createCellStyleDati(wb);
		XSSFCellStyle cs_tot = createCellStyleTotali(wb);
		XSSFRow row_main = sheet.createRow(4);
		XSSFCell cell_a = row_main.createCell(0);
		
		cell_a.setCellValue("Tintoria");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(5);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("Base");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(6);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("TOTALE AUS TINTORIA");
		cell_a.setCellStyle(cs_tot);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(7);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("Diretti");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(8);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("Acidi");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(9);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("Reattivi");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(10);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("Disp pes");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(11);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("Disp ace");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(12);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("Ottici");
		cell_a.setCellStyle(cs_dati);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(13);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("TOTALE COLORANTI");
		cell_a.setCellStyle(cs_tot);
		row_main.setHeight(row_heigh);
		
		row_main = sheet.createRow(14);
		cell_a = row_main.createCell(0);
		cell_a.setCellValue("TOTALE AUS FINIX");
		cell_a.setCellStyle(cs_tot);
		row_main.setHeight(row_heigh);
		
		CreationHelper ch = wb.getCreationHelper();
		int col_index_abb = 1;
		int col_index_fod = 2;
		int col_index_fs = 3;
		
		for (String key : al_classi_show)
		{
			Hashtable<String, Double> ht_val = hm_totale2classe.get(key);
			String classe = getCellValueClass(key);
			int row2write = tm_class2row.get(classe);
			XSSFRow row_curr = sheet.getRow(row2write);
			XSSFCell cell_abb = row_curr.createCell(col_index_abb);
			XSSFCell cell_fod = row_curr.createCell(col_index_fod);
			XSSFCell cell_fs = row_curr.createCell(col_index_fs);
			
			if (ht_val == null)
			{
				cell_abb.setCellValue(0d);
				cell_fod.setCellValue(0d);
				cell_fs.setCellValue(0d);
			}
			else
			{
				cell_abb.setCellValue(ht_val.get("abb"));
				cell_fod.setCellValue(ht_val.get("fodera"));
				cell_fs.setCellValue(ht_val.get("fs"));
			}
			
			if (classe.equals("Finix"))
			{
				cell_abb.setCellStyle(cs_tot);
				cell_fod.setCellStyle(cs_tot);
				cell_fs.setCellStyle(cs_tot);
			}
			else
			{
				cell_abb.setCellStyle(cs_dati);
				cell_fod.setCellStyle(cs_dati);
				cell_fs.setCellStyle(cs_dati);
			}
			
			cell_abb.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
			cell_fod.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
			cell_fs.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
			
			row_curr.setHeight(row_heigh);
		}
		
		//TOTALI RIGA
		setCellFormula(sheet, ch, 4,4, cs_dati, "SUM(B5:D5)");
		setCellFormula(sheet, ch, 5,4, cs_dati, "SUM(B6:D6)");
		setCellFormula(sheet, ch, 6,4, cs_tot, "SUM(B7:D7)");
		setCellFormula(sheet, ch, 7,4, cs_dati, "SUM(B8:D8)");
		setCellFormula(sheet, ch, 8,4, cs_dati, "SUM(B9:D9)");
		setCellFormula(sheet, ch, 9,4, cs_dati, "SUM(B10:D10)");
		setCellFormula(sheet, ch, 10,4, cs_dati, "SUM(B11:D11)");
		setCellFormula(sheet, ch, 11,4, cs_dati, "SUM(B12:D12)");
		setCellFormula(sheet, ch, 12,4, cs_dati, "SUM(B13:D13)");
		setCellFormula(sheet, ch, 13,4, cs_tot, "SUM(B14:D14)");
		setCellFormula(sheet, ch, 14,4, cs_tot, "SUM(B15:D15)");
		
		//TOTALI COLONNA
		setCellFormula(sheet, ch, 6, col_index_abb, cs_tot, "SUM(B5:B6)");
		setCellFormula(sheet, ch, 6, col_index_fod, cs_tot, "SUM(C5:C6)");
		setCellFormula(sheet, ch, 6, col_index_fs, cs_tot, "SUM(D5:D6)");
		setCellFormula(sheet, ch, 13, col_index_abb, cs_tot, "SUM(B8:B13)");
		setCellFormula(sheet, ch, 13, col_index_fod, cs_tot, "SUM(C8:C13)");
		setCellFormula(sheet, ch, 13, col_index_fs, cs_tot, "SUM(D8:D13)");
		
		for (int i = 0; i <= 4; i++)
			sheet.setColumnWidth(i, 4625);
	}
	
	private void setCellFormula(XSSFSheet sheet, CreationHelper ch, int row_index, int col_index, XSSFCellStyle cellStyle, String formula)
	{
		XSSFRow row_tot = sheet.getRow(row_index);
		XSSFCell cell_tot = row_tot.getCell(col_index);
		
		if (cell_tot == null)
			cell_tot = row_tot.createCell(col_index);
		
		cell_tot.setCellFormula(formula);
		cell_tot.setCellStyle(cellStyle);
		cell_tot.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	}
	
	private void createExcel()
	{
		try
		{
			XSSFWorkbook wb = new XSSFWorkbook();
			XSSFSheet sheet = wb.createSheet();
			
			creaIntestazione(wb, sheet);
			creaFoglioEuro(wb, sheet);
			
			String s_file_dest = met.getSaveFolder("export", "CucinaColori").getAbsolutePath() +
					"\\costi_coloranti" + met.getCurrentTSconS() + ".xlsx";
			File f = new File(s_file_dest);
			FileOutputStream fos = new FileOutputStream(f);
			
			wb.write(fos);
			
			fos.close();
			
			new OpenDocument(f);
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo creaExcel in EXP_CostoColoranti");
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
		}
	}
	
	private String getCellValueClass(String in)
	{
		switch (in)
		{
			case "diretto":
				return "Diretti";
			case "acido":
				return "Acidi";
			case "reattivo":
				return "Reattivi";
			case "disp pes":
				return "Disp pes";
			case "disp ace":
				return "Disp ace";
			case "ottico":
				return "Ottici";
			case "finix":
				return "Finix";
			case "base":
				return "Base";
			case "tintoria":
				return "Tintoria";
			default:
				return "";
		}
	}
	
	private XSSFCellStyle createCellStyleData(XSSFWorkbook wb)
	{
		XSSFCellStyle cs = wb.createCellStyle();
		XSSFFont font = wb.createFont();
		
		font.setFontName("Verdana");
		font.setFontHeight(9);
		font.setBold(true);
		
		cs.setVerticalAlignment(VerticalAlignment.CENTER);
		cs.setFont(font);
		
		return cs;
	}
	
	private XSSFCellStyle createCellStyleIntestazione(XSSFWorkbook wb)
	{
		XSSFCellStyle cs = wb.createCellStyle();
		XSSFFont font = wb.createFont();
		
		font.setFontName("Verdana");
		font.setFontHeight(9);
		font.setBold(true);
		
		cs.setBorderLeft(BorderStyle.THIN);
		cs.setBorderRight(BorderStyle.THIN);
		cs.setBorderTop(BorderStyle.THIN);
		cs.setBorderBottom(BorderStyle.THIN);
		cs.setAlignment(HorizontalAlignment.CENTER);
		cs.setVerticalAlignment(VerticalAlignment.CENTER);
		cs.setFont(font);
		
		return cs;
	}
	
	private XSSFCellStyle createCellStyleDati(XSSFWorkbook wb)
	{
		XSSFCellStyle cs = wb.createCellStyle();
		XSSFFont font = wb.createFont();
		
		font.setFontName("Verdana");
		font.setFontHeight(9);
		
		cs.setBorderLeft(BorderStyle.THIN);
		cs.setBorderRight(BorderStyle.THIN);
		cs.setBorderTop(BorderStyle.THIN);
		cs.setBorderBottom(BorderStyle.THIN);
		cs.setAlignment(HorizontalAlignment.CENTER);
		cs.setVerticalAlignment(VerticalAlignment.CENTER);
		cs.setFont(font);
		cs.setWrapText(true);
		
		return cs;
	}
	
	private XSSFCellStyle createCellStyleTotali(XSSFWorkbook wb)
	{
		XSSFCellStyle cs = wb.createCellStyle();
		XSSFFont font = wb.createFont();
		
		font.setFontName("Verdana");
		font.setFontHeight(10);
		font.setBold(true);
		
		cs.setBorderLeft(BorderStyle.THIN);
		cs.setBorderRight(BorderStyle.THIN);
		cs.setBorderTop(BorderStyle.THIN);
		cs.setBorderBottom(BorderStyle.THIN);
		cs.setAlignment(HorizontalAlignment.CENTER);
		cs.setVerticalAlignment(VerticalAlignment.CENTER);
		cs.setFont(font);
		cs.setWrapText(true);
		
		return cs;
	}
}