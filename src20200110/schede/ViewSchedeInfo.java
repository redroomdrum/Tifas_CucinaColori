package schede;

import com.toedter.calendar.JDateChooser;
import cucinacolorigestione.jf_listino;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.LayoutStyle;
import javax.swing.WindowConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class ViewSchedeInfo extends javax.swing.JFrame
{
    public ViewSchedeInfo()
    {
	initComponents();
	
	al_schede = sing.getSchede();
    }
    
    public void run()
    {	
	setCBoxFornitori();
	setTableStyle();
	fillTable(filtra());
	
	met.centerFrame(this);
	this.setVisible(true);
    }
    
    private void setTableStyle()
    {
	int i_dim_codice = 70;
	int i_dim_nome = 320;
	int i_dim_fornitore = 180;
	int i_dim_tipo = 120;
	int i_dim_v_msds = 110;
	int i_dim_data_msds = 120;
	int i_dim_scheda_pres = 60;
	
	met.setLarghezzaColonna(jt_view_data, i_dim_codice, "Codice");
	met.setLarghezzaColonna(jt_view_data, i_dim_nome, "Nome");
	met.setLarghezzaColonna(jt_view_data, i_dim_fornitore, "Fornitore");
	met.setLarghezzaColonna(jt_view_data, i_dim_tipo, "Tipo");
	met.setLarghezzaColonna(jt_view_data, i_dim_v_msds, "Ver. MSDS");
	met.setLarghezzaColonna(jt_view_data, i_dim_data_msds, "Data MSDS");
	met.setLarghezzaColonna(jt_view_data, i_dim_scheda_pres, "MSDS");
	met.setLarghezzaColonna(jt_view_data, i_dim_scheda_pres, "ST");
	
	ArrayList<Integer> al_center = new ArrayList<>();
	
	al_center.add(0);
	al_center.add(4);
	al_center.add(5);
	al_center.add(6);
	al_center.add(7);
	
	met.centerTextInCol(jt_view_data, al_center);
    }
    
    private void setCBoxFornitori()
    {
	ArrayList<String> al_fornitori = getDistinctFornitori();
	
	jcb_fornitori.addItem("");
	
	for (String s : al_fornitori)
	    jcb_fornitori.addItem(s);
    }
    
    private ArrayList<String> getDistinctFornitori()
    {
	ArrayList<String> al_out = new ArrayList<>();
	
	for (ProdottoScheda ps : al_schede)
	    if (!al_out.contains(ps.getFornitore()))
		al_out.add(ps.getFornitore());
	
	Collections.sort(al_out);
	
	return al_out;
    }
    
    private ArrayList<ProdottoScheda> filtra()
    {
	ArrayList<ProdottoScheda> al_out = new ArrayList<>();
	String fornitore = jcb_fornitori.getSelectedItem() == null ? "" : jcb_fornitori.getSelectedItem().toString();
	Date d_max_ver = jdc_data_versione.getDate();
	boolean b_solo_schede_no_pres = jcheck_no_pres_schede.isSelected();
	boolean b_colorante = jcheck_colorante.isSelected();
	boolean b_ottico = jcheck_ottico.isSelected();
	boolean b_prodotto = jcheck_prodotto.isSelected();
	boolean b_manutenzione = jcheck_manutenzione.isSelected();
	ArrayList<String> al_tipi_prod_ok = new ArrayList<>();
	
	if (b_colorante)
	    al_tipi_prod_ok.add("colorante");
	
	if (b_ottico)
	    al_tipi_prod_ok.add("ottico");
	
	if (b_prodotto)
	    al_tipi_prod_ok.add("prodotto");
	
	if (b_manutenzione)
	    al_tipi_prod_ok.add("manutenzione");
	
	for (ProdottoScheda ps : al_schede)
	{
	    if (!fornitore.isEmpty())
		if (!ps.getFornitore().equals(fornitore))
		    continue;
	    
	    if (!al_tipi_prod_ok.contains(ps.getTipo()))
		continue;
	    
	    if (b_solo_schede_no_pres)
	    {
		if (ps.getTipo().equals("prodotto"))		    
		{
		    if (ps.hasSicurezza() && ps.hasTecnica())
			continue;
		}
		else
		{
		    if (ps.hasSicurezza())
			continue;
		}
	    }
	    
	    if (d_max_ver != null)
	    {
		LocalDate ld_check = d_max_ver.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		
		if (ps.getData() == null)
		    continue;
		
		if (ps.getData().isAfter(ld_check))
		    continue;
	    }
	    
	    al_out.add(ps);
	}
	
	return al_out;
    }
    
    private void fillTable(ArrayList<ProdottoScheda> al_dati)
    {
	clearTable();
	
	DefaultTableModel dtm = (DefaultTableModel)jt_view_data.getModel();
	
	for (ProdottoScheda ps : al_dati)
	{
	    Vector v_row = new Vector();
	    
	    v_row.add(ps.getCodice());
	    v_row.add(ps.getNome());
	    v_row.add(ps.getFornitore());
	    v_row.add(ps.getTipo());
	    
	    if (ps.getVersione() != null)
		v_row.add(ps.getVersione());
	    else
		v_row.add("");
	    
	    if (ps.getData() != null)
		v_row.add(ps.getData().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
	    else
		v_row.add("");
	    
	    if (ps.hasSicurezza())
		v_row.add("Si");
	    else
		v_row.add("No");
	    
	    if (ps.getTipo().equals("prodotto"))
	    {
		if (ps.hasTecnica())
		    v_row.add("Si");
		else
		    v_row.add("No");
	    }
	    else
		v_row.add("");
	    
	    dtm.addRow(v_row);
	}
	
	met.updateRowHeights(jt_view_data);
    }
    
    private void clearTable()
    {
	DefaultTableModel dtm = (DefaultTableModel)jt_view_data.getModel();
	
	for (int i = dtm.getRowCount() - 1; i >= 0; i--)
	    dtm.removeRow(i);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jLabel1 = new JLabel();
        jp_filtri = new JPanel();
        jLabel2 = new JLabel();
        jcb_fornitori = new JComboBox<>();
        jLabel3 = new JLabel();
        jcheck_colorante = new JCheckBox();
        jcheck_ottico = new JCheckBox();
        jcheck_prodotto = new JCheckBox();
        jcheck_manutenzione = new JCheckBox();
        jLabel4 = new JLabel();
        jdc_data_versione = new JDateChooser();
        jcheck_no_pres_schede = new JCheckBox();
        jb_applica = new JButton();
        jScrollPane1 = new JScrollPane();
        jt_view_data = new JTable();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new Dimension(1100, 825));
        setMinimumSize(new Dimension(1100, 825));
        setResizable(false);

        jLabel1.setFont(new Font("Verdana", 1, 16)); // NOI18N
        jLabel1.setText("Controllo documentazione");

        jp_filtri.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0)));

        jLabel2.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel2.setText("Fornitore:");

        jcb_fornitori.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel3.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel3.setText("Tipo:");

        jcheck_colorante.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jcheck_colorante.setSelected(true);
        jcheck_colorante.setText("Colorante");

        jcheck_ottico.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jcheck_ottico.setSelected(true);
        jcheck_ottico.setText("Ottico");

        jcheck_prodotto.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jcheck_prodotto.setSelected(true);
        jcheck_prodotto.setText("Prodotto");

        jcheck_manutenzione.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jcheck_manutenzione.setSelected(true);
        jcheck_manutenzione.setText("Manutenzione");

        jLabel4.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel4.setText("Data versione: prima del");

        jdc_data_versione.setDateFormatString("yyyy-MM-dd");
        jdc_data_versione.setEnabled(false);
        jdc_data_versione.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jcheck_no_pres_schede.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jcheck_no_pres_schede.setSelected(true);
        jcheck_no_pres_schede.setText("Solo schede non presenti");
        jcheck_no_pres_schede.addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent evt)
            {
                jcheck_no_pres_schedeStateChanged(evt);
            }
        });

        jb_applica.setFont(new Font("Verdana", 1, 14)); // NOI18N
        jb_applica.setText("APPLICA");
        jb_applica.setCursor(new Cursor(Cursor.HAND_CURSOR));
        jb_applica.addMouseListener(new MouseAdapter()
        {
            public void mousePressed(MouseEvent evt)
            {
                jb_applicaMousePressed(evt);
            }
        });

        GroupLayout jp_filtriLayout = new GroupLayout(jp_filtri);
        jp_filtri.setLayout(jp_filtriLayout);
        jp_filtriLayout.setHorizontalGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_filtriLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(jp_filtriLayout.createSequentialGroup()
                        .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                            .addComponent(jcheck_ottico, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcheck_colorante))
                        .addGap(18, 18, 18)
                        .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addComponent(jcheck_prodotto, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcheck_manutenzione, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jcb_fornitori, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(jp_filtriLayout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addComponent(jcheck_no_pres_schede, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jp_filtriLayout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jdc_data_versione, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 107, Short.MAX_VALUE))))
                    .addGroup(GroupLayout.Alignment.TRAILING, jp_filtriLayout.createSequentialGroup()
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jb_applica)))
                .addContainerGap())
        );
        jp_filtriLayout.setVerticalGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_filtriLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(jp_filtriLayout.createSequentialGroup()
                        .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcb_fornitori, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                            .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(jcheck_colorante, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcheck_prodotto, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel3, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jp_filtriLayout.createSequentialGroup()
                        .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel4, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jdc_data_versione, GroupLayout.Alignment.LEADING, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(jcheck_no_pres_schede, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jp_filtriLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jcheck_ottico, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcheck_manutenzione, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_applica))
                .addContainerGap())
        );

        jt_view_data.setFont(new Font("Monospaced", 0, 14)); // NOI18N
        jt_view_data.setModel(new DefaultTableModel(
            new Object [][]
            {
            },
            new String []
            {
                "Codice", "Nome", "Fornitore", "Tipo",
                "Ver. MSDS", "Data MSDS", "MSDS", "ST"
            }
        )
        {
            public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        }

    );
    jt_view_data.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    jt_view_data.setRowHeight(25);
    jt_view_data.addMouseListener(new MouseAdapter()
    {
        public void mousePressed(MouseEvent evt)
        {
            jt_view_dataMousePressed(evt);
        }
    });
    jScrollPane1.setViewportView(jt_view_data);

    	GroupLayout layout = new GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jLabel1)
                    .addGap(0, 0, Short.MAX_VALUE))
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(jScrollPane1, GroupLayout.Alignment.TRAILING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jp_filtri, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 280, Short.MAX_VALUE)))
                    .addContainerGap())))
    );
    layout.setVerticalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jLabel1)
            .addGap(18, 18, 18)
            .addComponent(jp_filtri, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
            .addGap(18, 18, 18)
            .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 615, Short.MAX_VALUE)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_applicaMousePressed(MouseEvent evt)//GEN-FIRST:event_jb_applicaMousePressed
    {//GEN-HEADEREND:event_jb_applicaMousePressed
        fillTable(filtra());
    }//GEN-LAST:event_jb_applicaMousePressed

    private void jcheck_no_pres_schedeStateChanged(ChangeEvent evt)//GEN-FIRST:event_jcheck_no_pres_schedeStateChanged
    {//GEN-HEADEREND:event_jcheck_no_pres_schedeStateChanged
        if (jcheck_no_pres_schede.isSelected())
	{
	    jdc_data_versione.setDate(null);
	    jdc_data_versione.setEnabled(false);
	}
	else
	    jdc_data_versione.setEnabled(true);
    }//GEN-LAST:event_jcheck_no_pres_schedeStateChanged

    private void jt_view_dataMousePressed(MouseEvent evt)//GEN-FIRST:event_jt_view_dataMousePressed
    {//GEN-HEADEREND:event_jt_view_dataMousePressed
        int sel_row = jt_view_data.getSelectedRow();
	
	if (sel_row < 0)
	    return;
	
	int i_res = JOptionPane.showConfirmDialog(this, 
		"Vuoi visualizzare le informazioni relative al prodotto selezionato?",
		"",
		JOptionPane.YES_NO_OPTION, 
		JOptionPane.QUESTION_MESSAGE);
	
	if (i_res == JOptionPane.YES_OPTION)
	{
	    String codice = jt_view_data.getValueAt(sel_row, 0).toString();
	    jf_listino listino = new jf_listino(codice);
	}
    }//GEN-LAST:event_jt_view_dataMousePressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JLabel jLabel1;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JScrollPane jScrollPane1;
    private JButton jb_applica;
    private JComboBox<String> jcb_fornitori;
    private JCheckBox jcheck_colorante;
    private JCheckBox jcheck_manutenzione;
    private JCheckBox jcheck_no_pres_schede;
    private JCheckBox jcheck_ottico;
    private JCheckBox jcheck_prodotto;
    private JDateChooser jdc_data_versione;
    private JPanel jp_filtri;
    private JTable jt_view_data;
    // End of variables declaration//GEN-END:variables

    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private ArrayList<ProdottoScheda> al_schede = new ArrayList<>();
    private MSDS_Sing sing = MSDS_Sing.getInstance(false);
    private Metodi met = new Metodi();
}