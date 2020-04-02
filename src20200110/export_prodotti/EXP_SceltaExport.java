package export_prodotti;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import javax.swing.JOptionPane;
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
 * @author T.BERNASCONI
 */
public class EXP_SceltaExport extends javax.swing.JFrame
{
    public EXP_SceltaExport(String s_tipo)
    {
	initComponents();
	tipo = s_tipo;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jl_titolo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jdc_inizio = new com.toedter.calendar.JDateChooser();
        jdc_fine = new com.toedter.calendar.JDateChooser();
        jl_tipo = new javax.swing.JLabel();
        jcb_tipo = new javax.swing.JComboBox<>();
        jb_crea = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(282, 197));
        setResizable(false);

        jl_titolo.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jl_titolo.setText("Export quantità prodotti utilizzata");

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel2.setText("Data inizio:");

        jLabel3.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel3.setText("Data fine:");

        jdc_inizio.setDateFormatString("yyyy-MM-dd");

        jdc_fine.setDateFormatString("yyyy-MM-dd");

        jl_tipo.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jl_tipo.setText("Tipo:");

        jcb_tipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Coloranti", "Prodotti", "Coloranti e prodotti" }));

        jb_crea.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jb_crea.setText("Crea export");
        jb_crea.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jb_creaMousePressed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jl_titolo)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel2)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jdc_inizio, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jl_tipo, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jdc_fine, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcb_tipo, 0, 274, Short.MAX_VALUE))))
                    .addComponent(jb_crea, javax.swing.GroupLayout.DEFAULT_SIZE, 354, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jl_titolo)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jdc_inizio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(jdc_fine, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jl_tipo)
                    .addComponent(jcb_tipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jb_crea)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_creaMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_creaMousePressed
    {//GEN-HEADEREND:event_jb_creaMousePressed
	hm_dati = new TreeMap<>();

	if (jdc_inizio == null || jdc_fine == null)
	{
	    JOptionPane.showMessageDialog(this,
		    "Inserire sia la data di inizio sia la data di fine",
		    "Date mancanti",
		    JOptionPane.WARNING_MESSAGE);

	    return;
	}

	if (jdc_inizio.getDate() == null || jdc_fine.getDate() == null)
	{
	    JOptionPane.showMessageDialog(this,
		    "Inserire sia la data di inizio sia la data di fine",
		    "Date mancanti",
		    JOptionPane.WARNING_MESSAGE);

	    return;
	}

	Date d_start = jdc_inizio.getDate();
	Date d_end = jdc_fine.getDate();

	if (d_end.getTime() < d_start.getTime())
	{
	    JOptionPane.showMessageDialog(this,
		    "La data di fine non può essere precedente alla data di inizio",
		    "Date errate",
		    JOptionPane.WARNING_MESSAGE);

	    return;
	}

	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	String s_data_inizio = sdf.format(d_start);
	String s_data_fine = sdf.format(d_end);
	String s_tipo = jcb_tipo.getSelectedItem().toString();

	switch (tipo)
	{
	    case "Consumo":
		getDati(s_data_inizio, s_data_fine, s_tipo);
		createExcel(s_data_inizio, s_data_fine, s_tipo);
		break;
	    case "Costo totale":
		EXP_CostoColoranti cc = new EXP_CostoColoranti(s_data_inizio, s_data_fine);

		cc.run();
		break;
	    case "Consumo per lotto":
		EXP_ProdottiQtaLotto pql = new EXP_ProdottiQtaLotto(s_data_inizio, s_data_fine, s_tipo);

		pql.run();
		break;
	}
    }//GEN-LAST:event_jb_creaMousePressed

    public void run()
    {
	met.centerFrame(this);

	String s_export_qta = "Export quantità prodotti utilizzata";
	String s_export_qta_lotto = "Export quantità prodotti utilizzata per lotti";
	String s_export_costo = "Export totale costo coloranti (classi tintoriali)";

	switch (tipo)
	{
	    case "Consumo":
		jl_titolo.setText(s_export_qta);
		jl_tipo.setVisible(true);
		jcb_tipo.setVisible(true);
		setDate();
		break;
	    case "Costo totale":
		jl_titolo.setText(s_export_costo);
		jl_tipo.setVisible(false);
		jcb_tipo.setVisible(false);
		setDate();
		break;
	    case "Consumo per lotto":
		jl_titolo.setText(s_export_qta_lotto);
		jl_tipo.setVisible(true);
		jcb_tipo.setVisible(true);
		setDateGiornaliere();
		break;
	}

	this.setVisible(true);
    }

    private void setDate()
    {
	Calendar cal = Calendar.getInstance();

	cal.set(Calendar.MONTH, cal.get(Calendar.MONTH) - 1);
	cal.set(Calendar.DAY_OF_MONTH, 1);

	jdc_inizio.setDate(cal.getTime());

	cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));

	jdc_fine.setDate(cal.getTime());
    }

    private void setDateGiornaliere()
    {
	jdc_inizio.setDate(new Date());
	jdc_fine.setDate(new Date());
    }

    private void getDati(String s_inizio, String s_fine, String s_tipo)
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
		Hashtable ht = (Hashtable) v_res_prodotti.get(i);
		String codice = (String) ht.get("ap.codice");

		s_id_prodotti += "'" + codice + "',";
	    }

	    Hashtable ht_temp = (Hashtable) v_res_prodotti.get(v_res_prodotti.size() - 1);
	    String s_codice = (String) ht_temp.get("ap.codice");

	    s_id_prodotti += "'" + s_codice + "')";

	    String sql_select_qta = "SELECT pcc.id_prodotto, f.nome, SUM(pcc.peso_lotto) "
		    + "FROM prodotti_uso_cc pcc, fornitore f "
		    + "WHERE pcc.codice_fornitore = f.codice "
		    + "AND pcc.data_inserimento >= '" + s_inizio + " 00:00:00' "
		    + "AND pcc.data_inserimento <= '" + s_fine + " 23:59:59' "
		    + "AND pcc.id_prodotto IN " + s_id_prodotti + " "
		    + "GROUP BY pcc.id_prodotto, f.nome "
		    + "ORDER BY pcc.id_prodotto";
	    System.out.println(sql_select_qta);
	    Vector v_par = new Vector();

	    v_par.add("id_prodotto");
	    v_par.add("fornitore");
	    v_par.add("qta");

	    Vector v_res_qta = con.getResult(sql_select_qta, v_par);

	    con.close();

	    for (Object o : v_res_prodotti)
	    {
		Hashtable ht = (Hashtable) o;
		String codice = (String) ht.get("ap.codice");
		String nome = (String) ht.get("ap.nome");
		String fornitore = (String) ht.get("f.nome");
		String tipo = (String) ht.get("ap.tipo");
		String classe = (String) ht.get("ap.classe");
		EXP_ProdottoInfo pi = new EXP_ProdottoInfo();

		pi.setCodice(codice);
		pi.setNome(nome);
		pi.setFornitore(fornitore);
		pi.setTipo(tipo);
		pi.setClasse(classe);

		hm_dati.put(fornitore + ";" + nome + ";" + codice, pi);
	    }

	    for (Object o : v_res_qta)
	    {
		Hashtable ht = (Hashtable) o;
		String id_prodotto = (String) ht.get("id_prodotto");
		String fornitore = (String)ht.get("f.nome");
		Double d_qta = Double.parseDouble((String) ht.get("qta"));
		EXP_ProdottoInfo pi = hm_dati.get(getMapKeyByCode(id_prodotto, fornitore));

		if (d_qta != null && pi != null)
		{
		    pi.setQtaUsata(d_qta);
		    
		    if (hm_dati.containsKey(getMapKeyByCode(id_prodotto, fornitore)))
			hm_dati.replace(getMapKeyByCode(id_prodotto, fornitore), pi);
		}
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private String getMapKeyByCode(String id_prodotto, String fornitore)
    {
	for (Map.Entry<String, EXP_ProdottoInfo> entry : hm_dati.entrySet())
	{
	    EXP_ProdottoInfo pi = entry.getValue();

	    if (pi.getCodice().equals(id_prodotto) && pi.getFornitore().equals(fornitore))
		return entry.getKey();
	}

	return "";
    }

    private void createExcel(String s_inizio, String s_fine, String s_tipo_prod)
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
	cell.setCellValue("Dal " + s_inizio + " al " + s_fine);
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
	cell.setCellValue("Consumo");
	cell.setCellStyle(stile_intestazione);

	row_num++;

	for (Map.Entry<String, EXP_ProdottoInfo> entry : hm_dati.entrySet())
	{
	    EXP_ProdottoInfo pi = entry.getValue();
	    String s_codice = pi.getCodice();
	    String s_nome = pi.getNome();
	    String s_fornitore = pi.getFornitore();
	    String s_tipo = pi.getTipo();
	    String s_classe = pi.getClasse();
	    double qta_usata = met.approssimaDouble(pi.getQtaUsata(), 1);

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
		cell.setCellValue(qta_usata);
		cell.setCellStyle(stile_dati);

		row_num++;
	    }
	}

	sheet.setColumnWidth(0, 2500);
	sheet.setColumnWidth(1, 10000);
	sheet.setColumnWidth(2, 6500);
	sheet.setColumnWidth(3, 4500);
	sheet.setColumnWidth(4, 3500);
	sheet.setColumnWidth(5, 5500);

	try
	{
	    s_file_dest = met.getSaveFolder("export", "CucinaColori").getAbsolutePath()
		    + "\\consumo_prodotti_" + met.getCurrentTSconS() + ".xlsx";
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

    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private TreeMap<String, EXP_ProdottoInfo> hm_dati = new TreeMap<>();
    private String s_file_dest = "";
    private double d_divisione = 10.5;
    private String tipo = "";
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JButton jb_crea;
    private javax.swing.JComboBox<String> jcb_tipo;
    private com.toedter.calendar.JDateChooser jdc_fine;
    private com.toedter.calendar.JDateChooser jdc_inizio;
    private javax.swing.JLabel jl_tipo;
    private javax.swing.JLabel jl_titolo;
    // End of variables declaration//GEN-END:variables
}