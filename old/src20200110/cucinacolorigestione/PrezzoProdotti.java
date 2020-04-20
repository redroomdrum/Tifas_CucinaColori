package cucinacolorigestione;

import fornitore.FornitoreSing;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.TreeMap;
import javax.swing.JOptionPane;
import my.metodi.ConnessionePG_1;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class PrezzoProdotti extends javax.swing.JDialog
{
    public PrezzoProdotti(java.awt.Frame parent, boolean modal, String codice_prodotto, String fornitore)
    {
	super(parent, modal);
	initComponents();
	
	this.codice_prodotto = codice_prodotto;
	this.fornitore = FornitoreSing.getInstance().getFornitoreByNome(fornitore).getCodice();
	
	jdc_data.setDate(new Date());
	
	met.centerFrame(this);
	this.setVisible(true);
    }
    
    private void inserisciPrezzo(String data, double prezzo)
    {
	try
	{
	    ConnessionePG_1 con = new ConnessionePG_1(dbTifas);
	    
	    String sql_delete = "DELETE FROM archivio_prezzi "
		    + "WHERE codice = '" + codice_prodotto + "' "
		    + "AND codice_fornitore = '" + fornitore + "' "
		    + "AND data = '" + data + "'";
	    
	    con.update(sql_delete);
	    
	    ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
	    TreeMap<String, String> tm_row = new TreeMap<>();
	    
	    tm_row.put("codice", codice_prodotto);
	    tm_row.put("prezzo", Double.toString(prezzo));	  
	    tm_row.put("data", data);
	    tm_row.put("codice_fornitore", fornitore);
	    al_row.add(tm_row);
	    
	    con.insertAl(al_row, "archivio_prezzi");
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
		    "Si è verificato un errore durante l'inserimento del prezzo",
		    "Errore",
		    JOptionPane.ERROR_MESSAGE);
	}
	catch (ParseException ex)
	{
	    System.err.println(ex.getMessage());
	    JOptionPane.showMessageDialog(this, 
		    "Si è verificato un errore durante l'inserimento del prezzo",
		    "Errore",
		    JOptionPane.ERROR_MESSAGE);
	}
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jtf_prezzo = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jdc_data = new com.toedter.calendar.JDateChooser();
        jb_inserisci = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(286, 167));
        setMinimumSize(new java.awt.Dimension(286, 167));
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Verdana", 1, 15)); // NOI18N
        jLabel1.setText("Inserimento prezzo");

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel2.setText("Prezzo:");

        jtf_prezzo.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel3.setText("Data prezzo:");

        jdc_data.setDateFormatString("yyyy-MM-dd");
        jdc_data.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N

        jb_inserisci.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jb_inserisci.setText("Inserisci");
        jb_inserisci.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jb_inserisciMousePressed(evt);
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
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel2))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jtf_prezzo, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jdc_data, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jb_inserisci, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jdc_data, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jtf_prezzo)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jb_inserisci)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_inserisciMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_inserisciMousePressed
    {//GEN-HEADEREND:event_jb_inserisciMousePressed
        String s_prezzo = jtf_prezzo.getText().trim();
	Date d_prezzo = jdc_data.getDate();
	
	if (d_prezzo == null)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Data del prezzo mancante",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    return;
	}
	
	if (s_prezzo.isEmpty())
	{
	    JOptionPane.showMessageDialog(this, 
		    "Prezzo mancante",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    return;
	}
	
	s_prezzo = s_prezzo.replace(",", ".");
	
	double prezzo = 0d;
	
	try
	{
	    prezzo = Double.parseDouble(s_prezzo);
	}
	catch (NumberFormatException ex)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Il prezzo deve essere un numero maggiore di zero",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    return;
	}
	
	if (prezzo <= 0)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Il prezzo deve essere un numero maggiore di zero",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    return;
	}
	
	inserisciPrezzo(sdf.format(d_prezzo), prezzo);
    }//GEN-LAST:event_jb_inserisciMousePressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JButton jb_inserisci;
    private com.toedter.calendar.JDateChooser jdc_data;
    private javax.swing.JTextField jtf_prezzo;
    // End of variables declaration//GEN-END:variables

    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private String codice_prodotto = "";
    private String fornitore = "";
}