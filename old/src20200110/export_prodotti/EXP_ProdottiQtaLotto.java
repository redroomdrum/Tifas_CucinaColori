package export_prodotti;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFPrintSetup;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 *
 * @author t.bernasconi
 */
public class EXP_ProdottiQtaLotto 
{
    private TreeMap<String, EXP_ProdottoInfoLotto> hm_dati = new TreeMap<>();
    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private String data_inizio = "";
    private String data_fine = "";
    private String s_tipo = "";
    private String s_file_dest = "";
    
    public EXP_ProdottiQtaLotto(String data_start, String data_end, String s_tipo)
    {
	data_inizio = data_start;
	data_fine = data_end;
	this.s_tipo = s_tipo;
    }
    
    public void run()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select_all = "SELECT ap.codice, ap.nome, f.nome, ap.tipo, ap.classe "
                    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
                    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.uso = 't' "
                    + "AND ap.codice != 'temp' "
		    + "AND ap.tipo != 'manutenzione' ";
            
            if (s_tipo.equals("Prodotti"))
                sql_select_all += "AND ap.tipo = 'prodotto' ";
            else if (s_tipo.equals("Coloranti"))
                sql_select_all += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
            
            sql_select_all += "ORDER BY f.nome, ap.nome";
            System.out.println(sql_select_all);
            
            Vector v_res_prodotti = con.getResult(sql_select_all);
            
            String s_id_prodotti = "(";
            
            for (int i = 0; i < v_res_prodotti.size() - 1; i++)
            {
                Hashtable ht = (Hashtable)v_res_prodotti.get(i);
                String codice = (String)ht.get("ap.codice");
                
                s_id_prodotti += "'" + codice + "',";
            }
            
            Hashtable ht_temp = (Hashtable)v_res_prodotti.get(v_res_prodotti.size() - 1);
            String s_codice = (String)ht_temp.get("ap.codice");
                
            s_id_prodotti += "'" + s_codice + "')";
	    
	    String sql_select_qta = "SELECT pcc.id_prodotto, f.nome, pcc.lotto, SUM(pcc.peso_lotto) "
                    + "FROM prodotti_uso_cc pcc, fornitore f "
                    + "WHERE pcc.codice_fornitore = f.codice "
		    + "AND pcc.data_inserimento >= '" + data_inizio + " 00:00:00' "
                    + "AND pcc.data_inserimento <= '" + data_fine + " 23:59:59' "
                    + "AND pcc.id_prodotto IN " + s_id_prodotti + " "
                    + "GROUP BY pcc.id_prodotto, f.nome, pcc.lotto "
		    + "ORDER BY pcc.id_prodotto, pcc.lotto";
	    System.out.println(sql_select_qta);
            Vector v_par = new Vector();
            
            v_par.add("id_prodotto");
            v_par.add("fornitore");
	    v_par.add("lotto");
            v_par.add("qta");
            
            Vector v_res_qta = con.getResult(sql_select_qta, v_par);
	    
	    con.close();
	    
	    for (Object o : v_res_prodotti)
            {
                Hashtable ht = (Hashtable)o;
                String codice = (String)ht.get("ap.codice");
                String nome = (String)ht.get("ap.nome");
                String fornitore = (String)ht.get("f.nome");
                String tipo = (String)ht.get("ap.tipo");
                String classe = (String)ht.get("ap.classe");
                EXP_ProdottoInfoLotto pi = new EXP_ProdottoInfoLotto();
                
                pi.setCodice(codice);
                pi.setNome(nome);
                pi.setFornitore(fornitore);
                pi.setTipo(tipo);
                pi.setClasse(classe);
                
                hm_dati.put(fornitore + ";" + nome + ";" + codice, pi);
            }
	    
	    for (Object o : v_res_qta)
            {
                Hashtable ht = (Hashtable)o;
                String id_prodotto = (String)ht.get("id_prodotto");
                String fornitore = (String)ht.get("fornitore");
		String lotto = (String)ht.get("lotto");
                Double d_qta = Double.parseDouble((String)ht.get("qta"));
                EXP_ProdottoInfoLotto pi = hm_dati.get(getMapKeyByCode(id_prodotto, fornitore));
                
                if (d_qta != null && pi != null)
                {
                    pi.addLottoQta(lotto, d_qta);
		    
                    if (hm_dati.containsKey(getMapKeyByCode(id_prodotto, fornitore)))
                        hm_dati.replace(getMapKeyByCode(id_prodotto, fornitore), pi);
                }
            }
	    
	    createExcel();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private String getMapKeyByCode(String id_prodotto, String fornitore)
    {
        for (Map.Entry<String, EXP_ProdottoInfoLotto> entry : hm_dati.entrySet())
        {
            EXP_ProdottoInfoLotto pi = entry.getValue();
            
            if (pi.getCodice().equals(id_prodotto) && pi.getFornitore().equals(fornitore))
                return entry.getKey();
        }
        
        return "";
    }
    
    private void createExcel()
    {
        int row_num = 0;
        XSSFWorkbook wb = new XSSFWorkbook();
        XSSFSheet sheet = wb.createSheet();
        XSSFCellStyle stile_intestazione = setStileIntestazione(wb);
        XSSFCellStyle stile_dati = setStileDati(wb);        
        
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setPaperSize(XSSFPrintSetup.A4_PAPERSIZE);        
        
        XSSFRow row = sheet.createRow(row_num);
        XSSFCell cell = row.createCell(0);
        
        cell.setCellValue("Periodo");
        cell.setCellStyle(stile_intestazione);
        
        cell = row.createCell(1);        
        cell.setCellValue("Dal " + data_inizio + " al " + data_fine);
        cell.setCellStyle(stile_intestazione);
        
        row_num++;
        row = sheet.createRow(row_num);
        
        cell = row.createCell(0);
        cell.setCellValue("Codice");
        cell.setCellStyle(stile_intestazione);
        
        cell = row.createCell(1);        
        cell.setCellValue("Nome");
        cell.setCellStyle(stile_intestazione);
        
        cell = row.createCell(2);        
        cell.setCellValue("Fornitore");
        cell.setCellStyle(stile_intestazione);
        
        cell = row.createCell(3);        
        cell.setCellValue("Tipo");
        cell.setCellStyle(stile_intestazione);
        
        cell = row.createCell(4);        
        cell.setCellValue("Classe");
        cell.setCellStyle(stile_intestazione);
        
        cell = row.createCell(5);        
        cell.setCellValue("Lotto");
        cell.setCellStyle(stile_intestazione);
        
        cell = row.createCell(6);        
        cell.setCellValue("Consumo");
        cell.setCellStyle(stile_intestazione);
        
        row_num++;
        
        for (Map.Entry<String, EXP_ProdottoInfoLotto> entry : hm_dati.entrySet())
        {
	    EXP_ProdottoInfoLotto pi = entry.getValue();
            String s_codice = pi.getCodice();
            String s_nome = pi.getNome();
            String s_fornitore = pi.getFornitore();
            String s_tipo = pi.getTipo();
            String s_classe = pi.getClasse();
	    TreeMap<String, Double> tm_lotto2qta = pi.getTmLotto2qta();
	    
	    for (Map.Entry<String, Double> entry_qta : tm_lotto2qta.entrySet())
	    {
		String lotto = entry_qta.getKey();
		double qta_usata = met.approssimaDouble(entry_qta.getValue(), 1);
		
		if (qta_usata > 0.0)
		{
		    row = sheet.createRow(row_num);

		    cell = row.createCell(0);
		    cell.setCellValue(s_codice);
		    cell.setCellStyle(stile_dati);

		    cell = row.createCell(1);
		    cell.setCellValue(s_nome);
		    cell.setCellStyle(stile_dati);

		    cell = row.createCell(2);
		    cell.setCellValue(s_fornitore);
		    cell.setCellStyle(stile_dati);

		    cell = row.createCell(3);
		    cell.setCellValue(s_tipo);
		    cell.setCellStyle(stile_dati);

		    cell = row.createCell(4);
		    cell.setCellValue(s_classe);
		    cell.setCellStyle(stile_dati);

		    cell = row.createCell(5);
		    cell.setCellValue(lotto);
		    cell.setCellStyle(stile_dati);
                
		    cell = row.createCell(6);
		    cell.setCellValue(qta_usata);
		    cell.setCellStyle(stile_dati);
		    
		    row_num++;
	        }
	    }
        }
        
        sheet.setColumnWidth(0, 2500);
        sheet.setColumnWidth(1, 10000);
        sheet.setColumnWidth(2, 6500);
        sheet.setColumnWidth(3, 4500);
        sheet.setColumnWidth(4, 3500);
        sheet.setColumnWidth(5, 6500);
        sheet.setColumnWidth(6, 5500);
        
        try
        {
            s_file_dest = met.getSaveFolder("export", "CucinaColori").getAbsolutePath() +
                    "\\consumo_prodotti_" + met.getCurrentTSconS()+ ".xlsx";
            FileOutputStream fos = new FileOutputStream(s_file_dest);

            wb.write(fos);

            fos.close();
            
            new OpenDocument(new File(s_file_dest));
        }
        catch (FileNotFoundException ex)
        {
            System.err.println(ex.getMessage());
        }
        catch (IOException ex)
        {
            System.err.println(ex.getMessage());
        }
    }
    
    private XSSFFont setFontIntestazione(XSSFWorkbook wb)
    {
        XSSFFont f = wb.createFont();
        
        f.setBold(true);
        
        return f;
    }
    
    private XSSFFont setFontDati(XSSFWorkbook wb)
    {
        XSSFFont f = wb.createFont();
        
        f.setBold(false);
        
        return f;        
    }
    
    private XSSFCellStyle setStileIntestazione(XSSFWorkbook wb)
    {
        XSSFCellStyle cs = wb.createCellStyle();
        
        cs.setFont(setFontIntestazione(wb));
        cs.setWrapText(true);
        cs.setVerticalAlignment(VerticalAlignment.CENTER);
        cs.setAlignment(HorizontalAlignment.CENTER);
        
        return cs;
    }
    
    private XSSFCellStyle setStileDati(XSSFWorkbook wb)
    {
        XSSFCellStyle cs = wb.createCellStyle();
        
        cs.setFont(setFontDati(wb));
        cs.setWrapText(true);
        cs.setVerticalAlignment(VerticalAlignment.CENTER);
        cs.setAlignment(HorizontalAlignment.LEFT);
        
        return cs;
    }
}