package export_prodotti;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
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
 * @author T.BERNASCONI
 */
public class EXP_SceltaExportMensile extends javax.swing.JFrame
{
    public EXP_SceltaExportMensile(String s_tipo)
    {
	initComponents();
	tipo = s_tipo;
	setAnni();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jl_titolo = new javax.swing.JLabel();
        jl_tipo = new javax.swing.JLabel();
        jcb_tipo = new javax.swing.JComboBox<>();
        jb_crea = new javax.swing.JButton();
        jl_tipo1 = new javax.swing.JLabel();
        jcb_mese = new javax.swing.JComboBox<>();
        jl_tipo2 = new javax.swing.JLabel();
        jcb_anno = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(282, 197));
        setResizable(false);

        jl_titolo.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jl_titolo.setText("Export quantità prodotti utilizzata");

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

        jl_tipo1.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jl_tipo1.setText("Mese:");

        jcb_mese.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "","1","2","3","4","5","6","7","8","9","10","11","12"}));

        jl_tipo2.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jl_tipo2.setText("Anno:");

        jcb_anno.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {}));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jb_crea, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jl_tipo1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jcb_mese, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jl_titolo)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jl_tipo2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jcb_anno, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jl_tipo, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jcb_tipo, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jl_titolo)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jl_tipo1)
                    .addComponent(jcb_mese, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jl_tipo2)
                    .addComponent(jcb_anno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jl_tipo)
                    .addComponent(jcb_tipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addComponent(jb_crea)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void setAnni()
    {
	Calendar cal = Calendar.getInstance();
	int anno_fine = cal.get(Calendar.YEAR);
	
	jcb_anno.addItem("");
	
	for (Integer i = 2016; i <= anno_fine; i++)
	    jcb_anno.addItem(i.toString());
    }

    private void jb_creaMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_creaMousePressed
    {//GEN-HEADEREND:event_jb_creaMousePressed
	String s_tipo = jcb_tipo.getSelectedItem().toString();

	switch (tipo)
	{
	    case "Consumo":
		getDati(s_tipo);
		createExcel(s_tipo);
		break;
	    default:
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
		break;
	    default:
		break;
	}

	this.setVisible(true);
    }

    private void getDati(String s_tipo)
    {
	Integer anno = Integer.parseInt(jcb_anno.getSelectedItem().toString());
	Integer mese = Integer.parseInt(jcb_mese.getSelectedItem().toString());

	String s_inizio = anno + "-" + mese + "-" + "1";
	String s_fine = anno + "-" + (mese + 1) + "-" + "1";
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select_all = "SELECT ap.codice, ap.nome, f.nome, ap.tipo, ap.classe, ap.stato_fisico "
		    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.uso = 't' "
		    + "AND ap.codice != 'temp' "
		    + "AND ap.tipo != 'manutenzione' ";

	    if (s_tipo.trim().equals("Prodotti"))
		sql_select_all += "AND ap.tipo = 'prodotto' ";
	    else if (s_tipo.trim().equals("Coloranti"))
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
		    + "AND pcc.data_inserimento <= '" + s_fine + " 00:00:00' "
		    + "AND pcc.id_prodotto IN " + s_id_prodotti + " "
		    + "GROUP BY pcc.id_prodotto, f.nome "
		    + "ORDER BY pcc.id_prodotto";
	    System.out.println(sql_select_qta);
	    Vector v_par = new Vector();
	    
	    hm_dati = new TreeMap<>();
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
		pi.setStatoFisico((String) ht.get("ap.stato_fisico"));

		hm_dati.put(fornitore + ";" + nome + ";" + codice, pi);
	    }

	    for (Object o : v_res_qta)
	    {
		Hashtable ht = (Hashtable) o;
		String id_prodotto = (String) ht.get("id_prodotto");
		String fornitore = (String)ht.get("fornitore");
		Double d_qta = Double.parseDouble((String) ht.get("qta"));
		EXP_ProdottoInfo pi = hm_dati.get(getMapKeyByCode(id_prodotto, fornitore));

		if ( pi != null)
		{
		    pi.setQtaUsata(d_qta);
		    
		    if (hm_dati.containsKey(getMapKeyByCode(id_prodotto, fornitore)))
			hm_dati.replace(getMapKeyByCode(id_prodotto, fornitore), pi);
		}
	    }

	    setGiacPremio(anno.toString(), mese.toString());
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private void setGiacPremio(String anno, String mese)
    {
	String s_data = anno + "-" + mese + "-01";
	String prec_mese = getPrecMese(anno, mese);
	HashMap<String, TreeMap<Date, Double>> hm_giac = new HashMap<>();
	HashMap<String, Double> hm_arrivi = getArrivoPolvere(s_data);
	HashMap<String, Double> hm_aperti = getApertoLiquidi(s_data);

	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT pg.codice_prodotto, f.nome, pg.data_giacenza, pg.qta "
		    + "FROM prodotti_giacenza pg, fornitore f "
		    + "WHERE pg.codice_fornitore = f.codice "
		    + "AND pg.data_giacenza IN ('" + s_data + "', '" + prec_mese + "') "
		    + "ORDER BY pg.data_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable) o;
		String codice_prodotto = (String) ht.get("pg.codice_prodotto");
		String fornitore = (String)ht.get("f.nome");
		Date data_giacenza = getDateFromString((String) ht.get("pg.data_giacenza"));
		double qta = Double.parseDouble((String) ht.get("pg.qta"));
		TreeMap<Date, Double> tm = hm_giac.getOrDefault(
			codice_prodotto + ";" + fornitore, new TreeMap<Date, Double>());

		tm.put(data_giacenza, qta);
		hm_giac.put(codice_prodotto + ";" + fornitore, tm);
	    }

	    for (Map.Entry<String, EXP_ProdottoInfo> entry : hm_dati.entrySet())
	    {
		String codice = entry.getKey().split(";")[entry.getKey().split(";").length - 1].trim();
		String fornitore = entry.getKey().split(";")[0].trim();
		EXP_ProdottoInfo exp_pi = entry.getValue();

		if (hm_giac.containsKey(codice + ";" + fornitore))
		{
		    TreeMap<Date, Double> tm_temp = hm_giac.get(codice + ";" + fornitore);
		    double precedente = 0;
		    double corrente = 0;
		    int count = 0;

		    for (Map.Entry<Date, Double> entry_tm : tm_temp.entrySet())
		    {
			if (count == 0)
			    precedente = entry_tm.getValue();
			else
			    corrente = entry_tm.getValue();

			count++;
		    }

		    double giac = 0;

		    if (exp_pi.getStatoFisico().equals("polvere"))
			giac = precedente - corrente + hm_arrivi.getOrDefault(codice + ";" + fornitore, 0d);

		    else if (exp_pi.getStatoFisico().equals("liquido"))
			giac = precedente - corrente + hm_aperti.getOrDefault(codice + ";" + fornitore, 0d);

		    exp_pi.setQtaUsata(giac);

		    hm_dati.replace(entry.getKey(), exp_pi);
		}
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private HashMap<String, Double> getArrivoPolvere(String data)
    {
	HashMap<String, Double> out = new HashMap<>();
	String next_month = getSuccMese(data.split("-")[0], data.split("-")[1]);

	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT pin.codice_prodotto, f.nome, SUM(pin.peso_lotto * pin.numero_lotti) "
		    + "FROM prodotti_in pin, fornitore f "
		    + "WHERE pin.codice_fornitore = f.codice "
		    + "AND pin.data_arrivo >= '" + data + "' "
		    + "AND pin.data_arrivo < '" + next_month + "' "
		    + "GROUP BY pin.codice_prodotto, f.nome";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable) o;
		String codice_prodotto = (String) ht.get("pin.codice_prodotto");
		String fornitore = (String) ht.get("f.nome");
		double d_qta = 0;

		if (ht.get("SUM(pin.peso_lotto * pin.numero_lotti)") != null)
		    d_qta = Double.parseDouble((String) ht.get("SUM(pin.peso_lotto * pin.numero_lotti)"));

		out.put(codice_prodotto + ";" + fornitore, d_qta);
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}

	return out;
    }

    private HashMap<String, Double> getApertoLiquidi(String data)
    {
	HashMap<String, Double> out = new HashMap<>();
	String next_month = getSuccMese(data.split("-")[0], data.split("-")[1]);

	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT pcc.id_prodotto, f.nome, SUM(pcc.peso_lotto) "
		    + "FROM prodotti_uso_cc pcc, fornitore f "
		    + "WHERE pcc.codice_fornitore = f.codice "
		    + "AND pcc.data_inserimento >= '" + data + "' "
		    + "AND pcc.data_inserimento < '" + next_month + "' "
		    + "GROUP BY pcc.id_prodotto, f.nome";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable) o;
		String codice_prodotto = (String) ht.get("pcc.id_prodotto");
		String fornitore = (String) ht.get("f.nome");
		double d_qta = 0;

		if (ht.get("SUM(pcc.peso_lotto)") != null)
		    d_qta = Double.parseDouble((String) ht.get("SUM(pcc.peso_lotto)"));

		out.put(codice_prodotto + ";" + fornitore, d_qta);
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}

	return out;
    }

    private String getPrecMese(String anno, String mese)
    {
	Calendar c = Calendar.getInstance();

	c.set(Calendar.YEAR, Integer.parseInt(anno));
	c.set(Calendar.MONTH, Integer.parseInt(mese) - 2);
	c.set(Calendar.DAY_OF_MONTH, 1);

	return new SimpleDateFormat("yyyy-MM-dd").format(c.getTime());
    }

    private String getSuccMese(String anno, String mese)
    {
	Calendar c = Calendar.getInstance();

	c.set(Calendar.YEAR, Integer.parseInt(anno));
	c.set(Calendar.MONTH, Integer.parseInt(mese));
	c.set(Calendar.DAY_OF_MONTH, 1);

	return new SimpleDateFormat("yyyy-MM-dd").format(c.getTime());
    }

    private Date getDateFromString(String data)
    {
	try
	{
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	    Date d_out = sdf.parse(data);

	    return d_out;
	}
	catch (ParseException ex)
	{
	    return null;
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

    private void createExcel(String s_tipo_prod)
    {
	Integer anno = Integer.parseInt(jcb_anno.getSelectedItem().toString());
	Integer mese = Integer.parseInt(jcb_mese.getSelectedItem().toString());

	String s_inizio = anno + "-" + mese + "-" + "1";
	String s_fine = anno + "-" + (mese + 1) + "-" + "1";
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
    private javax.swing.JButton jb_crea;
    private javax.swing.JComboBox<String> jcb_anno;
    private javax.swing.JComboBox<String> jcb_mese;
    private javax.swing.JComboBox<String> jcb_tipo;
    private javax.swing.JLabel jl_tipo;
    private javax.swing.JLabel jl_tipo1;
    private javax.swing.JLabel jl_tipo2;
    private javax.swing.JLabel jl_titolo;
    // End of variables declaration//GEN-END:variables
}
