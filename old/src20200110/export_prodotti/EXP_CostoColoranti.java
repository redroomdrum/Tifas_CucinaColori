package export_prodotti;

import cucinacolorigestione.OpenDocument;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.Vector;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class EXP_CostoColoranti 
{    
    public EXP_CostoColoranti(String data_inizio, String data_fine)
    {
	this.data_inizio = data_inizio;
	this.data_fine = data_fine;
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
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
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
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable)o;
		String codice = (String)ht.get("ap.codice");
		String nome = (String)ht.get("ap.nome");
		String fornitore = (String)ht.get("f.nome");
		String lotto = (String)ht.get("pcc.lotto");
		String classe_spec = (String)ht.get("ap.classe_spec");
		int peso_lotto = Integer.parseInt((String)ht.get("SUM(pcc.peso_lotto)"));
		String map_key = codice + ";" + lotto + ";" + fornitore;
		EXP_Prodotto p = new EXP_Prodotto();
		
		p.setCodice(codice);
		p.setNome(nome);
		p.setFornitore(fornitore);
		p.setLotto(lotto);
		p.setSommaQtaLotto(peso_lotto);
		p.setClasseSpec(classe_spec);
		p.setTipo((String)ht.get("ap.tipo"));
		
		hm_prodotti.put(map_key, p);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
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
		System.out.println(sql_select);
		Vector v_res = con.getResult(sql_select);
		
		for (Object o : v_res)
		{
		    Hashtable ht = (Hashtable)o;
		    String data_bolla = (String)ht.get("pi.data_arrivo_bolla");
		    
		    p.addDataBolla(data_bolla);
		}
		
		hm_prodotti.replace(entry.getKey(), p);
	    }
	    
	    con.close();
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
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
		    System.out.println(sql_select);
		    Vector v_res = con.getResult(sql_select);	

		    if (!v_res.isEmpty())
		    {
			Hashtable ht = (Hashtable)v_res.get(0);
			double d_prezzo = Double.parseDouble((String)ht.get("ap.prezzo"));

			p.setPrezzoDataBolla(s_data, d_prezzo);
		    }
		}
		System.out.println(codice + " " + hm_data_bolla);
		hm_prodotti.replace(entry.getKey(), p);
	    }
	    
	    con.close();
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void composeHmProdottiPrezziSomma()
    {
	for (Map.Entry<String, EXP_Prodotto> entry : hm_prodotti.entrySet())
	{
	    EXP_Prodotto p = entry.getValue();
	    String key = p.getCodice();
	    double costo = p.getPrezzo();
	    
	    System.out.println("pppp " + key + " " + costo + " " + p.getSommaQtaLotto() + " " + p.getHmDataBolla2Prezzo());
	    
	    if (hm_prodotti_somma.containsKey(key))
	    {
		double d = hm_prodotti_somma.get(key);
		
		d += costo;
		hm_prodotti_somma.replace(key, d);
	    }
	    else
		hm_prodotti_somma.put(key, costo);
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
	    System.err.println(ex.getMessage());
	    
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
		    //+ "ORDER BY t.prodotto_codice";
            
            String sql_select_aus_jet = "SELECT l.reparto, t.prodotto_codice, SUM(t.qta) "
		    + "FROM lavorazione_tintura l, tint2prod_aus t "
		    + "WHERE t.tintura_numero = l.id_tintura "
		    + "AND l.data_pesatura_ricetta >= '" + getData6() + "' "
		    + "GROUP BY l.reparto, t.prodotto_codice ";
		   // + "ORDER BY t.prodotto_codice";            
            
	    String sql_select_tot = sql_select + " UNION " + sql_select_aus_jet;
            System.out.println(sql_select_tot);
	    Vector v_res = con.getResult(sql_select_tot);
	    
	    con.close();
	    
	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable)o;
		String reparto = (String)ht.get("l.reparto");
		String codice_prodotto = (String)ht.get("t.prodotto_codice");
		double d_qta = Double.parseDouble((String)ht.get("SUM(t.qta)"));
		EXP_Prodotto2RepartoPerc p2rp = hm_prodottoPerc2reparto.getOrDefault(codice_prodotto, new EXP_Prodotto2RepartoPerc());
		
		if (reparto.equals("jet"))
		    p2rp.setTotAbb(d_qta);
		else if (reparto.equals("fs"))
		    p2rp.setTotFs(d_qta);
		else if (reparto.equals("jigger"))
		    p2rp.setTotFodera(d_qta);
		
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
	}
    }
    
    private String getClasseSpecByCodice(String codice)
    {
	for (Map.Entry<String, EXP_Prodotto> entry : hm_prodotti.entrySet())
	{
	    String[] prod_key = entry.getKey().split(";");
	    
	    if (prod_key[0].equals(codice))
		return entry.getValue().getClasseSpec();
	}
	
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
			try
			{
			    ConnessionePG con = new ConnessionePG(dbTifas);
			    String sql_select = "SELECT dpa_finix_auto "
				    + "FROM archivio_prodotti "
				    + "WHERE codice = '" + prodotto.getCodice() + "'";
			    System.out.println(sql_select);
			    Vector v_res = con.getResult(sql_select);
			    
			    con.close();
			    
			    Hashtable ht = (Hashtable)v_res.get(0);
			    String auto = (String)ht.get("dpa_finix_auto");
			    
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
			    System.err.println(ex.getMessage());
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
                System.err.println("no data: " + entry.getKey());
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
	
	for (Map.Entry<String, Hashtable<String, Double>> entry : hm_totale2classe.entrySet())
	{
	    Hashtable<String, Double> ht = entry.getValue();
	    
	    System.out.println("Classe: " + entry.getKey() + 
		    " fs: " + ht.get("fs") + " abb: " + ht.get("abb") + " fodera: " + ht.get("fodera"));
	}
    }
    
    private void creaFoglioEuro(XSSFWorkbook wb)
    {
	XSSFSheet sheet = wb.getSheet("Euro");
	int start_row = 2;
	XSSFCellStyle cs_dati = createCellStyleDati(wb);
	XSSFCellStyle cs_tot = createCellStyleTotali(wb);
	CreationHelper ch = wb.getCreationHelper();
	short row_heigh = 500;
	
	for (Map.Entry<String, Hashtable<String, Double>> entry : hm_totale2classe.entrySet())
	{
	    String key = entry.getKey();
	    Hashtable<String, Double> ht_val = entry.getValue();
	    
	    if (key != null)
	    {
		XSSFRow row = sheet.createRow(start_row);
		XSSFCell cell = row.createCell(0);
		
		cell.setCellValue(getCellValueClass(key));
		cell.setCellStyle(cs_dati);	
		
		if (ht_val.get("abb") != 0d)
		{
		    cell = row.createCell(1);
		    cell.setCellValue(ht_val.get("abb"));
		    cell.setCellStyle(cs_dati);
		    cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
		}
		else
		{
		    cell = row.createCell(1);
		    cell.setCellStyle(cs_dati);  
		}
		
		if (ht_val.get("fodera") != 0d)
		{
		    cell = row.createCell(2);
		    cell.setCellValue(ht_val.get("fodera"));
		    cell.setCellStyle(cs_dati);
		    cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
		}
		else
		{
		    cell = row.createCell(2);
		    cell.setCellStyle(cs_dati);  
		}
		
		if (ht_val.get("fs") != 0d)
		{
		    cell = row.createCell(3);
		    cell.setCellValue(ht_val.get("fs"));
		    cell.setCellStyle(cs_dati);
		    cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
		}
		else
		{
		    cell = row.createCell(3);
		    cell.setCellStyle(cs_dati);  
		}
		
		String sum_formula_euro = "B" + (start_row + 1) + "+C" + (start_row + 1) + "+D"  + (start_row + 1);
		
		cell = row.createCell(4);
		cell.setCellFormula(sum_formula_euro);
		cell.setCellStyle(cs_dati);
		cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));   
		
		row.setHeight(row_heigh);
		
		start_row++;
	    }
	}
	
	XSSFRow row = sheet.createRow(start_row);
	XSSFCell cell = row.createCell(0);

	cell.setCellValue("TOTALE COLORANTI");
	cell.setCellStyle(cs_tot);

	String sum_formula = "SUMIF(A3:A" + start_row + ",\"Diretti\",B3:B" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Acidi\",B3:B" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp pes\",B3:B" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Reattivi\",B3:B" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp ace\",B3:B" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Ottici\",B3:B" + start_row + ")";
	cell = row.createCell(1);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	sum_formula = "SUMIF(A3:A" + start_row + ",\"Diretti\",C3:C" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Acidi\",C3:C" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp pes\",C3:C" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Reattivi\",C3:C" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp ace\",C3:C" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Ottici\",C3:C" + start_row + ")";
	cell = row.createCell(2);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	
	sum_formula = "SUMIF(A3:A" + start_row + ",\"Diretti\",D3:D" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Acidi\",D3:D" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp pes\",D3:D" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Reattivi\",D3:D" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp ace\",D3:D" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Ottici\",D3:D" + start_row + ")" ;
	cell = row.createCell(3);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	sum_formula = "SUMIF(A3:A" + start_row + ",\"Diretti\",E3:E" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Acidi\",E3:E" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp pes\",E3:E" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Reattivi\",E3:E" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Disp ace\",E3:E" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Ottici\",E3:E" + start_row + ")" ;
	cell = row.createCell(4);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	row.setHeight(row_heigh);
	
	start_row++;
	
	row = sheet.createRow(start_row);
	cell = row.createCell(0);

	cell.setCellValue("TOTALE AUS TINTORIA");
	cell.setCellStyle(cs_tot);

	sum_formula = "SUMIF(A3:A" + start_row + ",\"Tintoria\",B3:B" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Base\",B3:B" + start_row + ")" ;
	cell = row.createCell(1);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	sum_formula = "SUMIF(A3:A" + start_row + ",\"Tintoria\",C3:C" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Base\",C3:C" + start_row + ")" ;
	cell = row.createCell(2);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	
	sum_formula = "SUMIF(A3:A" + start_row + ",\"Tintoria\",D3:D" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Base\",D3:D" + start_row + ")" ;
	cell = row.createCell(3);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	sum_formula = "SUMIF(A3:A" + start_row + ",\"Tintoria\",E3:E" + start_row + ") + "
		+ "SUMIF(A3:A" + start_row + ",\"Base\",E3:E" + start_row + ")" ;
	cell = row.createCell(4);
	cell.setCellFormula(sum_formula);
	cell.setCellStyle(cs_tot);
	cell.getCellStyle().setDataFormat(ch.createDataFormat().getFormat("#,##0.00"));
	
	row.setHeight(row_heigh);
    }
    
    private void createExcel()
    {
	String template_path = "template/template.xlsx";
	
	try
	{
	    FileInputStream fis = new FileInputStream(template_path);
	    XSSFWorkbook wb = new XSSFWorkbook(fis);
	    
	    fis.close();
	    
	    creaFoglioEuro(wb);
	    
	    String data = met.getDataENGCorrente();
            String s_file_dest = met.getSaveFolder("export", "CucinaColori").getAbsolutePath() +
                    "\\costi_coloranti" +  met.getCurrentTSconS()+ ".xlsx";
            File f = new File(s_file_dest);
            FileOutputStream fos = new FileOutputStream(f);

            wb.write(fos);

            fos.close();
             
            OpenDocument od = new OpenDocument(f);    
	} 
	catch (FileNotFoundException ex) 
	{
	    ex.printStackTrace();
	} 
	catch (IOException ex) 
	{
	    ex.printStackTrace();
	}
    }
    
    private String getCellValueClass(String in)
    {
        switch (in) {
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
    
    private XSSFCellStyle createCellStyleDatiLire(XSSFWorkbook wb)
    {
	XSSFCellStyle cs = wb.createCellStyle();
	XSSFFont font = wb.createFont();
	
	font.setFontName("Verdana");
	font.setFontHeight(18);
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
    
    private XSSFCellStyle createCellStyleTotaliLire(XSSFWorkbook wb)
    {
	XSSFCellStyle cs = wb.createCellStyle();
	XSSFFont font = wb.createFont();
	
	font.setFontName("Verdana");
	font.setFontHeight(19);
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
    
    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private String data_inizio = "2017-12-01";
    private String data_fine = "2017-12-31";
    private double lira2euro = 1936.27;
    private HashMap<String, EXP_Prodotto> hm_prodotti = new HashMap<>();
    private HashMap<String, Double> hm_prodotti_somma = new HashMap<>();
    private HashMap<String, EXP_Prodotto2RepartoPerc> hm_prodottoPerc2reparto = new HashMap<>();
    private HashMap<String, Hashtable<String, Double>> hm_totale2classe = new HashMap<>();
}