/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package cucinacolorigestione;

import fornitore.FornitoreSing;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.MessagingException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.MetodiAS;
import my.metodi.SwitchDB;

public class ordine_crea extends javax.swing.JFrame
{
    public ordine_crea(int i, boolean view_only)
    {	
	initComponents();
	met.centerFrame(this);
	this.setVisible(true);

	setDimensioneColonne();
	jl_fornitore.setText("");

	if (!view_only)
	{
	    if (i != 0)
		colorantiOrdinati();
	}
	else
	{
	    id_ordine_view = i;
	    loadViewOrdine();
	}
    }
    
    private void setDimensioneColonne()
    {
	int i_dim_codice = 90;
	int i_dim_nome = 390;
	int i_dim_fornitore = 210;
	
	met.setLarghezzaColonna(jt_search, i_dim_codice, "Codice");
	met.setLarghezzaColonna(jt_search, i_dim_nome, "Nome");
	met.setLarghezzaColonna(jt_search, i_dim_fornitore, "Fornitore");
	
	int i_dim_codice_ordine = 90;
	int i_dim_nome_ordine = 300;
	int i_dim_fornitore_ordine = 210;
	
	met.setLarghezzaColonna(jt_ordine, i_dim_codice_ordine, "Codice");
	met.setLarghezzaColonna(jt_ordine, i_dim_nome_ordine, "Nome");
	met.setLarghezzaColonna(jt_ordine, i_dim_fornitore_ordine, "Fornitore");
	met.setLarghezzaColonna(jt_ordine, i_dim_codice_ordine, "Qta. (Kg)");
	
	ArrayList<Integer> al_center = new ArrayList<>();
	
	al_center.add(0);
	
	met.centerTextInCol(jt_search, al_center);
	
	ArrayList<Integer> al_center_ordine = new ArrayList<>();
	
	al_center_ordine.add(0);
	al_center_ordine.add(3);
	
	met.centerTextInCol(jt_ordine, al_center_ordine);
    }
    
    private void loadViewOrdine()
    {
	lockComponent();
	jl_id_ordine.setText("Id ordine: " + Integer.toString(id_ordine_view));
    }
    
    private void lockComponent()
    {
	jtf_nome.setEnabled(false);
	jtf_nome.setEditable(false);
	jtf_qta.setEnabled(false);
	jtf_qta.setEditable(false);
	jt_search.setEnabled(false);
	jButton2.setEnabled(false);
	jt_ordine.setEnabled(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jLabel1 = new javax.swing.JLabel();
        jtf_nome = new javax.swing.JTextField();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel2 = new javax.swing.JLabel();
        jtf_qta = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jl_id_ordine = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jl_fornitore = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jta_note = new javax.swing.JTextArea();
        jl_fornitore1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jt_search = new javax.swing.JTable();
        jScrollPane4 = new javax.swing.JScrollPane();
        jt_ordine = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Crea Ordine");
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel1.setText("Nome prodotto");

        jtf_nome.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_nome.addKeyListener(new java.awt.event.KeyAdapter()
        {
            public void keyPressed(java.awt.event.KeyEvent evt)
            {
                jtf_nomeKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt)
            {
                jtf_nomeKeyReleased(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel2.setText("Quantita:");

        jtf_qta.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_qta.addKeyListener(new java.awt.event.KeyAdapter()
        {
            public void keyPressed(java.awt.event.KeyEvent evt)
            {
                jtf_qtaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt)
            {
                jtf_qtaKeyReleased(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton2.setText("INSERISCI");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton2MousePressed(evt);
            }
        });

        jl_id_ordine.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_id_ordine.setText("Id ordine:");

        jButton4.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton4.setText("INVIA MAIL ORDINE");
        jButton4.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton4MousePressed(evt);
            }
        });

        jl_fornitore.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_fornitore.setText("Quantita:");

        jta_note.setColumns(20);
        jta_note.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jta_note.setRows(5);
        jScrollPane3.setViewportView(jta_note);

        jl_fornitore1.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_fornitore1.setText("Note");

        jt_search.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        jt_search.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "Codice", "Nome", "Fornitore"
            }
        )
        {
            public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        }
    );
    jt_search.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_search.setRowHeight(25);
    jt_search.addMouseListener(new java.awt.event.MouseAdapter()
    {
        public void mouseReleased(java.awt.event.MouseEvent evt)
        {
            jt_searchMouseReleased(evt);
        }
    });
    jScrollPane1.setViewportView(jt_search);

    jt_ordine.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
    jt_ordine.setModel(new javax.swing.table.DefaultTableModel(
        new Object [][]
        {

        },
        new String []
        {
            "Codice", "Nome", "Fornitore", "Qta. (Kg)"
        }
    )
    {
        public boolean isCellEditable(int r, int c)
        {
            return false;
        }
    }
    );
    jt_ordine.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_ordine.setRowHeight(25);
    jScrollPane4.setViewportView(jt_ordine);

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jScrollPane3)
                .addComponent(jSeparator1)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jl_id_ordine, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jtf_qta, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jtf_nome, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jl_fornitore, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(132, 132, 132))
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(253, 253, 253)
                    .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE))
                .addComponent(jScrollPane1)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jl_fornitore1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE))
                .addComponent(jScrollPane4))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(jtf_nome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(jtf_qta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(layout.createSequentialGroup()
                    .addGap(28, 28, 28)
                    .addComponent(jl_fornitore)))
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(18, 18, 18)
            .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
            .addComponent(jl_fornitore1)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jl_id_ordine)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jtf_nomeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_nomeKeyPressed
	// TODO add your handling code here:

    }//GEN-LAST:event_jtf_nomeKeyPressed

    private void jtf_nomeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_nomeKeyReleased
	// TODO add your handling code here:
	if (!jtf_nome.getText().equals(""))
	    ricercaColorante(jtf_nome.getText().toUpperCase());
    }//GEN-LAST:event_jtf_nomeKeyReleased

    private void jtf_qtaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qtaKeyPressed
	// TODO add your handling code here:
    }//GEN-LAST:event_jtf_qtaKeyPressed

    private void jtf_qtaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qtaKeyReleased
	// TODO add your handling code here:
    }//GEN-LAST:event_jtf_qtaKeyReleased

    private void jButton2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MousePressed
	if (!jButton2.isEnabled())
	    return;
	// aggiunta colorante 

	// se è il primo prodotto crea id
	boolean b_check_inserimento = true;
	boolean b_check_inserimento_primo = true;
	boolean b_check_peso = true;
	int i_procedi_inserimento = 1;

	if (i_id != -1)
	{
	    b_check_inserimento_primo = false;
	    i_procedi_inserimento = -1;
	}

	if (jt_search.getSelectedRow() < 0)
	    return;
	
	String codice_prodotto = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
	String nome_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();

	if (!b_check_inserimento_primo)
	{
	    i_procedi_inserimento = checkSameFornitore();
	}

	if (i_procedi_inserimento == 1)
	{
	    System.out.println("prodotto qta_" + (String) jtf_qta.getText() + "_");
	    int i_qta = 0;

	    if (((String) jtf_qta.getText()).trim().length() == 0)
	    {
		b_check_peso = false;
	    }
	    else
	    {
		try
		{
		    i_qta = Integer.parseInt((String) jtf_qta.getText());

		    if (i_qta == 0)
		    {
			b_check_peso = false;
		    }
		}

		catch (java.lang.NumberFormatException ex)
		{
		    b_check_peso = false;
		    b_check_inserimento_primo = false;
		}
	    }

	    if (b_check_inserimento == true && b_check_inserimento_primo == true
		    && b_check_peso == true)
	    {
		ConnessionePG conPG;
		try
		{
		    conPG = new ConnessionePG(dbTifas);
		    Vector v_par_barcode = new Vector();
		    v_par_barcode.add("barcode");

		    Vector v_result_barcode = conPG.getOnlyResult(""
			    + "SELECT MAX (id) FROM prodotti_ordine ", v_par_barcode);
		    String s_id = (String) v_result_barcode.get(0);

		    try
		    {
			i_id = Integer.parseInt(s_id);
		    }
		    catch (java.lang.NumberFormatException e)
		    {
			i_id = 0;
		    }
		    i_id++;
		    jl_id_ordine.setText("Id ordine: " + i_id);
                    
                    String s_insert_first_prodotto = "INSERT INTO prodotti_ordine ("
			    + "id_prodotto, codice_fornitore, qta_ordine, data_ordine, id) VALUES ("
			    + "'" + codice_prodotto + "'"
                            + ",'" + FornitoreSing.getInstance().getFornitoreByNome(nome_fornitore).getCodice() + "'"
                            + ", " + i_qta + ",'"
			    + met.getTimestampNow("all") + "'," + i_id + ")";


		    System.out.println(s_insert_first_prodotto);

		    conPG.update(s_insert_first_prodotto);

		    // fornitore
		    Vector v_par_fornitore = new Vector();
		    v_par_fornitore.add("fornitore");
		    v_par_fornitore.add("email");
		    String s_fornitore
			    = "SELECT f.nome, f.email  "
			    + " FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f,"
                            + " fornitore f "
			    + " WHERE ap.codice = ap2f.codice_prodotto "
                            + " AND ap2f.codice_fornitore = f.codice "
			    + " AND ap.codice = '" + codice_prodotto + "' "
                            + " AND f.codice = '" + FornitoreSing.getInstance().getFornitoreByNome(nome_fornitore).getCodice() + "'";
                    
		    System.out.println(s_fornitore);

		    Vector v_res_for = conPG.getResult(s_fornitore, v_par_fornitore);

		    ht_fornitore = (Hashtable) v_res_for.get(0);

		    conPG.close();
		}
		catch (SQLException ex)
		{
		    System.out.println(ex.getMessage());
		}
		catch (ArrayIndexOutOfBoundsException e)
		{
                    System.out.println(e.getMessage());
		}
		catch (NullPointerException ex)
		{
		    JOptionPane.showMessageDialog(this,
			    "Inserire un prodotto per effettuare l'ordine",
			    "Attenzione",
			    JOptionPane.WARNING_MESSAGE);
		}
		jtf_nome.setText("");
		jtf_qta.setText("");
		colorantiOrdinati();
		jtf_nome.requestFocus();
	    }
	    else if (b_check_inserimento_primo == false & b_check_inserimento == true
		    && b_check_peso == true)
	    {
		ConnessionePG conPG;
		try
		{
		    conPG = new ConnessionePG(dbTifas);
		    String s_insert_first_prodotto = "INSERT INTO prodotti_ordine ("
			    + "id_prodotto, codice_fornitore, qta_ordine, data_ordine, id) VALUES ("
			    + "'" + codice_prodotto + "'"
                            + ",'" + FornitoreSing.getInstance().getFornitoreByNome(nome_fornitore).getCodice() + "'"
                            + ", " + i_qta + ",'"
			    + met.getTimestampNow("all") + "'," + i_id + ")";

		    System.out.println(s_insert_first_prodotto);

		    conPG.update(s_insert_first_prodotto);

		    conPG.close();
		}
		catch (SQLException ex)
		{
		    JOptionPane.showMessageDialog(this,
			    "Prodotto già inserito in questo ordine",
			    "Attenzione",
			    JOptionPane.WARNING_MESSAGE);
		}

		catch (java.lang.NullPointerException ex)
		{
		    JOptionPane.showMessageDialog(this,
			    "Inserire un prodotto per effettuare l'ordine",
			    "Attenzione",
			    JOptionPane.WARNING_MESSAGE);
		}
		jtf_qta.setText("");
		jtf_nome.setText("");
		colorantiOrdinati();
		jtf_nome.requestFocus();
	    }

	    else if (b_check_peso == false)
	    {
		JOptionPane.showMessageDialog(this,
			"Inserire la quantità del prodotto per effettuare l'ordine",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);

	    }
	}
	else if (i_procedi_inserimento == -1)
	{
	    JOptionPane.showMessageDialog(this,
		    "Il prodotto che si sta tentando di ordinare non è stato trovato",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	}
	else if (i_procedi_inserimento == 0)
	{
	    JOptionPane.showMessageDialog(this,
		    "Il prodotto che si sta tentando di ordinare non è dello stesso fornitore di quelli inseriti",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	}
    }//GEN-LAST:event_jButton2MousePressed

    private int checkSameFornitore()
    {
	if (jt_search.getSelectedRow() < 0)
	    return -1;
	
	String fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();

	for (int i = 0; i < jt_ordine.getRowCount(); i++)
	{
	    String fornitore_search = jt_ordine.getValueAt(i, 2).toString();
	    
	    if (!fornitore_search.equals(fornitore))
		return -1;
	}
	
	return 1;
    }

    private void jButton4MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton4MousePressed
	Vector v_ordine = new Vector();
	for (int i = 0; i < jt_ordine.getRowCount(); i++)
	{
	    String nome = jt_ordine.getValueAt(i, 1).toString();
	    String qta = jt_ordine.getValueAt(i, 3).toString() + " Kg.";
	           System.out.println(nome + " " + qta);
	    v_ordine.add(nome + ":  " + qta);
	}

	try
	{
            
	    invioemail mail = new invioemail(v_ordine, ht_fornitore, i_id, jta_note.getText());
	    if (mail.mailInviata() == true)
	    {
		this.dispose();
	    }
	}
	catch (MessagingException ex)
	{
	    Logger.getLogger(ordine_crea.class.getName()).log(Level.SEVERE, null, ex);
	    System.out.println("Error " + ex.getMessage());
	}

    }//GEN-LAST:event_jButton4MousePressed

    private void jt_searchMouseReleased(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jt_searchMouseReleased
    {//GEN-HEADEREND:event_jt_searchMouseReleased
        jtf_qta.requestFocus();
    }//GEN-LAST:event_jt_searchMouseReleased

    public void colorantiOrdinati()
    {
	try
	{

	    Vector v_par = new Vector();
	    v_par.add("nome");
	    v_par.add("qta");
	    v_par.add("codice");
	    v_par.add("fornitore");

	    String s_sql = "SELECT ap.nome, po.qta_ordine, ap.codice, f.nome "
		    + "FROM archivio_prodotti ap, prodotti_ordine po, archivio_prodotti2fornitore ap2f, "
		    + "fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.codice = po.id_prodotto "
		    + "AND po.codice_fornitore = ap2f.codice_fornitore "
		    + "AND po.id = " + i_id;

	    System.out.println(s_sql);

	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_res = conPG.getResult(s_sql, v_par);

	    System.out.println(v_res.size() + " " + s_sql);
	    conPG.close();
	    
	    removeAllTableRows(jt_ordine);
	    DefaultTableModel dtm = (DefaultTableModel)jt_ordine.getModel();

	    if (v_res.size() >= 0)
		for (int i = 0; i < v_res.size(); i++)
		{
		    Hashtable ht_temp = (Hashtable) v_res.get(i);
		    Vector v_row = new Vector();
		    
		    v_row.add(ht_temp.get("codice"));
		    v_row.add(ht_temp.get("nome"));
		    v_row.add(ht_temp.get("fornitore"));
		    v_row.add(ht_temp.get("qta"));

		    dtm.addRow(v_row);
		}
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    System.out.println("SQL");
	}
    }

    private void removeAllTableRows(JTable jt)
    {
	DefaultTableModel dm = (DefaultTableModel)jt.getModel();
	int rowCount = dm.getRowCount();
	
	for (int i = rowCount - 1; i >= 0; i--) 
	    dm.removeRow(i);
    }
    
    public void ricercaColorante(String s)
    {
	removeAllTableRows(jt_search);
	
	Vector v_res = lp.getProdottiRicerca(s, true);
	DefaultTableModel dtm = (DefaultTableModel)jt_search.getModel();

	if (v_res.size() >= 0)
	    for (int i = 0; i < v_res.size(); i++)
	    {
		Prodotto p = (Prodotto)v_res.get(i);
		Vector v_row = new Vector();

		v_row.add(p.getCodice());
		v_row.add(p.getNome());
		v_row.add(p.getFornitore());

		dtm.addRow(v_row);
	    }
    }

    public String[] allineaVisore(Vector v_lista_in)
    {
	Vector v_lista_vis = metAS.allineaAuto(v_lista_in, 3);

	String[] sa_lista2 = new String[v_lista_vis.size()];

	for (int i = 0; i < sa_lista2.length; i++)
	{
	    sa_lista2[i] = (String) v_lista_vis.get(i);
	}

	return sa_lista2;
    }
   

    private int i_id = -1;
    private MetodiAS metAS = new MetodiAS();
    private Metodi met = new Metodi();
    private ListaProdotti lp = ListaProdotti.getIstance();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private Hashtable ht_fornitore = null;
    private int id_ordine_view = -1;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel jl_fornitore;
    private javax.swing.JLabel jl_fornitore1;
    private javax.swing.JLabel jl_id_ordine;
    private javax.swing.JTable jt_ordine;
    private javax.swing.JTable jt_search;
    private javax.swing.JTextArea jta_note;
    private javax.swing.JTextField jtf_nome;
    private javax.swing.JTextField jtf_qta;
    // End of variables declaration//GEN-END:variables
}