package cucinacolorigestione;

import fornitore.Fornitore;
import fornitore.FornitoreSing;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import my.metodi.*;

/**
 *
 * @author Paolo
 */
public class ins_cc extends javax.swing.JDialog
{
    public ins_cc(java.awt.Frame parent, boolean modal, String info, String nome, 
            String tipo ,String nm)
    {
	super(parent, modal);
	s_info = info;
	s_nome = nome;
	s_tipo = tipo;
        s_nome_fornitore = nm;

	initComponents();
	run();
    }

    private void run()
    {
	jl_colornate.setText(s_nome);
	jl_info.setText(s_info);
	System.out.println(s_tipo);
	
	if (s_tipo.equals("colorante auto"))
	    jcb_collocazione.addItem("Silos");
	else if (s_tipo.equals("colorante manuale"))
	    jcb_collocazione.addItem("Manuale");
	else
	{
	    jcb_collocazione.addItem("");
	    jcb_collocazione.addItem("Manuale");
	    jcb_collocazione.addItem("Cisterna");
	}

	setNumeroScatole();

	met.centerFrame(this);
	this.setVisible(true);
    }

    private void setNumeroScatole()
    {
	String s = s_info.split("->")[1];
	String numero = s.split("x")[1].replace("pz", "").trim();
	int i_numero = Integer.parseInt(numero);

	for (int i = 0; i < i_numero; i++)
	    jcb_scatole.addItem(i + 1);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jb_ok = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jcb_operatore = new javax.swing.JComboBox();
        jcb_collocazione = new javax.swing.JComboBox();
        jl_colornate = new javax.swing.JLabel();
        jl_info = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jcb_scatole = new javax.swing.JComboBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        jb_ok.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jb_ok.setText("OK");
        jb_ok.setMaximumSize(new java.awt.Dimension(530, 33));
        jb_ok.setMinimumSize(new java.awt.Dimension(530, 33));
        jb_ok.setPreferredSize(new java.awt.Dimension(530, 33));
        jb_ok.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_okMousePressed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        jLabel2.setText("Posizione prodotto");

        jLabel6.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        jLabel6.setText("Operatore");

        jcb_operatore.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        jcb_operatore.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Albanese Pierangelo","Di Silvestri Cristian","Maiorino Gabriele","Madeo Giuseppe","Vella Alessandro","Altro" }));
        jcb_operatore.setSelectedIndex(-1);
        jcb_operatore.setMaximumSize(new java.awt.Dimension(229, 24));
        jcb_operatore.setMinimumSize(new java.awt.Dimension(229, 24));
        jcb_operatore.setPreferredSize(new java.awt.Dimension(229, 24));

        jcb_collocazione.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        jcb_collocazione.setSelectedIndex(-1);
        jcb_collocazione.setMaximumSize(new java.awt.Dimension(229, 24));
        jcb_collocazione.setMinimumSize(new java.awt.Dimension(229, 24));
        jcb_collocazione.setPreferredSize(new java.awt.Dimension(229, 24));

        jl_colornate.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_colornate.setText("jLabel1");

        jl_info.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_info.setText("jLabel1");

        jLabel7.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        jLabel7.setText("Scatole");

        jcb_scatole.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        jcb_scatole.setMaximumSize(new java.awt.Dimension(229, 24));
        jcb_scatole.setMinimumSize(new java.awt.Dimension(229, 24));
        jcb_scatole.setPreferredSize(new java.awt.Dimension(229, 24));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jl_colornate)
                            .addComponent(jl_info))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jb_ok, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jcb_collocazione, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(83, 83, 83)
                                .addComponent(jcb_operatore, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(83, 83, 83)
                                .addComponent(jcb_scatole, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jl_colornate)
                .addGap(18, 18, 18)
                .addComponent(jl_info)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel7)
                    .addComponent(jcb_scatole, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jcb_operatore, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jcb_collocazione, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jb_ok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_okMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_okMousePressed
	try
	{
	    s_collocazione = (String) jcb_collocazione.getSelectedItem();
	    s_operatore = (String) jcb_operatore.getSelectedItem();

	    System.out.println("operatore " + s_operatore);

	    if (s_operatore == null)
	    {
		JOptionPane.showMessageDialog(this,
			"Inserire l'operatore.",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
		return;
	    }
	    if (s_collocazione == null)
	    {
		JOptionPane.showMessageDialog(this,
			"Inserire la collocazione del prodotto.",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
		return;
	    }

	    String s_lotto = s_info.split("->")[0].trim();
	    String s_peso_lotto = s_info.split("->")[1];
	    
	    s_peso_lotto = s_peso_lotto.split("Kg")[0];
	    s_peso_lotto = s_peso_lotto.trim();

	    int i_scatole = jcb_scatole.getSelectedIndex() + 1;
	    Calendar now = Calendar.getInstance();
	    my.metodi.ConnessionePG conPG = new my.metodi.ConnessionePG(dbTifas);
	    
	    for (int i = 0; i < i_scatole; i++)
	    {
		if (i == 0)
		    setDataFineLotto(s_nome.split("-")[0].trim(), s_collocazione, true);
		else
		    setDataFineLotto(s_nome.split("-")[0].trim(), s_collocazione, false);
		
		now.add(Calendar.SECOND, 1);
		
                String s_sql = "INSERT INTO prodotti_uso_cc (id_prodotto, lotto, "
			+ "peso_lotto, collocazione, operatore, codice_fornitore) "
			+ "VALUES ("
			+ "'" + s_nome.split("-")[0].trim() + "',"
			+ "'" + s_lotto + "'," 
			+ s_peso_lotto
			+ ",'" + s_collocazione + "',"
			+ "'" + s_operatore + "'"
			+ ",'" + FornitoreSing.getInstance().getFornitoreByNome(s_nome_fornitore).getCodice() + "')";

		System.out.println(s_sql);
		Logging.getInstance("cuc_col").addLogString(s_sql);
		conPG.update(s_sql);
	    }
	    
	    conPG.close();
	    this.dispose();
	}
	catch (SQLException ex)
	{
	    Logger.getLogger(ins_cc.class.getName()).log(Level.SEVERE, null, ex);
	}
    }//GEN-LAST:event_jb_okMousePressed

    private void setDataFineLotto(String codice_prodotto, String collocazione, boolean first)
    {
	try
	{
	    my.metodi.ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);
	    String sql = "UPDATE prodotti_uso_cc pcc3 ";

	    if (first)
		sql += "SET data_fine = now() ";
	    else
		sql += "SET data_fine = data_inserimento + INTERVAL '999 milliseconds' ";

	    sql += "WHERE "
		    + " data_fine is NULL "
		    + " AND (pcc3.id_prodotto, pcc3.lotto, pcc3.data_inserimento, pcc3.collocazione) = ("
		    + "SELECT pcc1.id_prodotto, pcc1.lotto, pcc1.data_inserimento, pcc1.collocazione "
		    + "FROM prodotti_uso_cc pcc1 "
		    + "WHERE pcc1.id_prodotto = '" + codice_prodotto + "' "
		    + "AND pcc1.collocazione = '" + collocazione + "' "
		    + "AND pcc1.data_inserimento = ("
		    + "SELECT MAX(pcc2.data_inserimento) "
		    + "FROM prodotti_uso_cc pcc2 "
		    + "WHERE pcc2.id_prodotto = '" + codice_prodotto + "' "
		    + "AND pcc2.collocazione = '" + collocazione + "' "
		    + ")"
		    + ")";
	    Logging.getInstance("cuc_col").addLogString(sql);
	    con.update(sql);
	    con.close();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private Metodi met = new Metodi();
    private MetodiAS metAS = new MetodiAS();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();    
    private String s_operatore = "";
    private String s_collocazione = "";
    private String s_tipo = "";
    private String s_info;
    private String s_nome;
    private String s_nome_fornitore;
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JButton jb_ok;
    private javax.swing.JComboBox jcb_collocazione;
    private javax.swing.JComboBox jcb_operatore;
    private javax.swing.JComboBox jcb_scatole;
    private javax.swing.JLabel jl_colornate;
    private javax.swing.JLabel jl_info;
    // End of variables declaration//GEN-END:variables
}