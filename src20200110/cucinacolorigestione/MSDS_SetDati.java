package cucinacolorigestione;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.TreeMap;
import javax.swing.JOptionPane;
import my.metodi.ConnessionePG_1;
import my.metodi.Metodi;
import my.metodi.QueryFilter;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class MSDS_SetDati extends javax.swing.JDialog
{
    public MSDS_SetDati(java.awt.Frame parent, boolean modal, 
            String codice_prodotto, String codice_fornitore)
    {
	super(parent, modal);
	initComponents();
	
	this.codice_prodotto = codice_prodotto;
        this.codice_fornitore = codice_fornitore;
	
	met.centerFrame(this);
	this.setVisible(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jdc_date = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        jtf_versione = new javax.swing.JTextField();
        jb_insert = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(286, 167));
        setMinimumSize(new java.awt.Dimension(286, 167));
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jLabel1.setText("Dati scheda di sicurezza");

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel2.setText("Data scheda:");

        jdc_date.setDateFormatString("yyyy-MM-dd");
        jdc_date.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel3.setText("Versione:");

        jtf_versione.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N

        jb_insert.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jb_insert.setText("Inserisci");
        jb_insert.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_insertMousePressed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jdc_date, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jtf_versione))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 82, Short.MAX_VALUE))
                    .addComponent(jb_insert, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jdc_date, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jtf_versione, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jb_insert)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_insertMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_insertMousePressed
    {//GEN-HEADEREND:event_jb_insertMousePressed
        String s_versione = jtf_versione.getText().trim();
	Date d_versione = jdc_date.getDate();
	
	if (d_versione == null)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Data della versione della scheda di sicurezza",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    return;
	}
	
	if (s_versione.isEmpty())
	    s_versione = null;
	
	ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
	TreeMap<String, String> tm_row = new TreeMap<>();
	
	tm_row.put("msds_versione", s_versione);
	tm_row.put("msds_data", sdf.format(d_versione));
	al_row.add(tm_row);
	
	ArrayList<QueryFilter> al_filter = new ArrayList<>();
	QueryFilter qf_prodotto = new QueryFilter();
	
	qf_prodotto.setNomeCampo("codice_prodotto");
	qf_prodotto.setTipoConfronto("=");
	qf_prodotto.setValore(codice_prodotto);
	
	al_filter.add(qf_prodotto);
        
        QueryFilter qf_fornitore = new QueryFilter();
        qf_fornitore.setNomeCampo("codice_fornitore");
	qf_fornitore.setTipoConfronto("=");
	qf_fornitore.setValore(codice_fornitore);
	
	al_filter.add(qf_fornitore);
	
	try
	{
	    ConnessionePG_1 con = new ConnessionePG_1(dbTifas);
	    
	    con.updateAl(al_row, al_filter, "archivio_prodotti2fornitore");
	    con.close();
	    
	    JOptionPane.showMessageDialog(this, 
		    "Inserimento effettuato correttamente",
		    "",
		    JOptionPane.INFORMATION_MESSAGE);
	    this.dispose();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    JOptionPane.showMessageDialog(this, 
		    "Si è verificato un errore durante l'inserimento dei dati della scheda di sicurezza",
		    "Errore",
		    JOptionPane.ERROR_MESSAGE);
	}
	catch (ParseException ex)
	{
	    System.err.println(ex.getMessage());
	    JOptionPane.showMessageDialog(this, 
		    "Si è verificato un errore durante l'inserimento dei dati della scheda di sicurezza",
		    "Errore",
		    JOptionPane.ERROR_MESSAGE);
	}
    }//GEN-LAST:event_jb_insertMousePressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JButton jb_insert;
    private com.toedter.calendar.JDateChooser jdc_date;
    private javax.swing.JTextField jtf_versione;
    // End of variables declaration//GEN-END:variables

    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private String codice_prodotto = "";
    private String codice_fornitore = "";
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private Metodi met = new Metodi();
}