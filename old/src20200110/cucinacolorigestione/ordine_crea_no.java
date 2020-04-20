package cucinacolorigestione;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.TreeMap;
import java.util.Vector;
import javax.mail.MessagingException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import my.metodi.*;

public class ordine_crea_no extends javax.swing.JFrame
{
    public ordine_crea_no(int i, boolean view_only)
    {	
	initComponents();
	met.centerFrame(this);
	this.setVisible(true);

	jl_fornitore.setText("");
	
	setTabellaColoranti();
	setTabellaOrdine();	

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
    
    private void setTabellaColoranti()
    {
	jt_coloranti.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	
	int i_dim_codice = 100;
	int i_dim_nome = 400;
	int i_dim_fornitore = 190;
	
	met.setLarghezzaColonna(jt_coloranti, i_dim_codice, "Codice");
	met.setLarghezzaColonna(jt_coloranti, i_dim_nome, "Nome");
	met.setLarghezzaColonna(jt_coloranti, i_dim_fornitore, "Fornitore");
    }
    
    private void setTabellaOrdine()
    {
	jt_ordine_ins.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	
	int i_dim_codice = 100;
	int i_dim_nome = 400;
	int i_dim_qta = 190;
	
	met.setLarghezzaColonna(jt_ordine_ins, i_dim_codice, "Codice");
	met.setLarghezzaColonna(jt_ordine_ins, i_dim_nome, "Nome");
	met.setLarghezzaColonna(jt_ordine_ins, i_dim_qta, "Qta (Kg.)");
    }
    
    private void loadViewOrdine()
    {
	lockComponent();
	jl_id_ordine.setText("Id ordine: " + Integer.toString(id_ordine_view));
	loadDatiOrdine();
    }
    
    private void loadDatiOrdine()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql = "SELECT id_prodotto, qta_ordine "
		    + "FROM prodotti_ordine "
		    + "WHERE id = " + Integer.toString(id_ordine_view) + " "
		    + "ORDER BY id_prodotto";
	    ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql);
	    
	    clearTable(jt_ordine_ins);
	    
	    DefaultTableModel dtm = (DefaultTableModel)jt_ordine_ins.getModel();
	    
	    for (TreeMap<String, String> tm : al_res)
	    {
		Vector v_row = new Vector();
		Prodotto p = lp.getProdottoByCodice(tm.get("id_prodotto"));
		
		v_row.add(p.getCodice());
		v_row.add(p.getNome());
		v_row.add(tm.get("qta_ordine"));
		
		dtm.addRow(v_row);
		
		String s_fornitore = "SELECT ap.fornitore, f.email  "
			    + "FROM archivio_prodotti ap, fornitore f "
			    + "WHERE ap.fornitore = f.nome "
			    + "AND codice = '" + p.getCodice() + "'";
		ArrayList<TreeMap<String, String>> al_res_mail = con.getResultAlTm(s_fornitore);
		TreeMap<String, String> tm_row = al_res_mail.get(0);
		
		ht_fornitore = new Hashtable();
		
		ht_fornitore.put("fornitore", tm_row.get("ap.fornitore"));
		ht_fornitore.put("email", tm_row.get("f.email"));
	    }
	    
	    con.close();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    JOptionPane.showMessageDialog(this, 
		    "Si è verificato un errore durante il caricamento dei dati\n"
			    + "dell'ordine selezionato",
		    "Errore", 
		    JOptionPane.ERROR_MESSAGE);
	}
    }
    
    private void lockComponent()
    {
	jtf_nome.setEnabled(false);
	jtf_nome.setEditable(false);
	jtf_qta.setEnabled(false);
	jtf_qta.setEditable(false);
	jt_coloranti.setEnabled(false);
	jButton2.setEnabled(false);
	jt_ordine_ins.setEnabled(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jtf_nome = new javax.swing.JTextField();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel2 = new javax.swing.JLabel();
        jtf_qta = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jl_id_ordine = new javax.swing.JLabel();
        jl_fornitore = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jta_note = new javax.swing.JTextArea();
        jl_fornitore1 = new javax.swing.JLabel();
        jp_search_prod = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jt_coloranti = new javax.swing.JTable();
        jp_ordine_ins = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jt_ordine_ins = new javax.swing.JTable();
        jb_invio_mail = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Crea Ordine");
        setMaximumSize(new java.awt.Dimension(735, 825));
        setMinimumSize(new java.awt.Dimension(735, 825));
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel1.setText("Nome prodotto");

        jtf_nome.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_nome.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_nomeKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_nomeKeyReleased(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel2.setText("Quantita:");

        jtf_qta.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_qta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_qtaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_qtaKeyReleased(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton2.setText("INSERISCI PRODOTTO");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton2MousePressed(evt);
            }
        });

        jl_id_ordine.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_id_ordine.setText("Id ordine:");

        jl_fornitore.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_fornitore.setText("Quantita:");

        jta_note.setColumns(20);
        jta_note.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jta_note.setRows(5);
        jScrollPane3.setViewportView(jta_note);

        jl_fornitore1.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_fornitore1.setText("Note");

        jt_coloranti.setFont(new java.awt.Font("Monospaced", 0, 16)); // NOI18N
        jt_coloranti.setModel(new javax.swing.table.DefaultTableModel(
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
    jt_coloranti.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_coloranti.setRowHeight(25);
    jt_coloranti.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mousePressed(java.awt.event.MouseEvent evt) {
            jt_colorantiMousePressed(evt);
        }
    });
    jScrollPane1.setViewportView(jt_coloranti);

    javax.swing.GroupLayout jp_search_prodLayout = new javax.swing.GroupLayout(jp_search_prod);
    jp_search_prod.setLayout(jp_search_prodLayout);
    jp_search_prodLayout.setHorizontalGroup(
        jp_search_prodLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addComponent(jScrollPane1)
    );
    jp_search_prodLayout.setVerticalGroup(
        jp_search_prodLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 202, Short.MAX_VALUE)
    );

    jt_ordine_ins.setFont(new java.awt.Font("Monospaced", 0, 16)); // NOI18N
    jt_ordine_ins.setModel(new javax.swing.table.DefaultTableModel(
        new Object [][]
        {
        },
        new String []
        {
            "Codice", "Nome", "Qta (Kg.)"
        }
    )
    {
        public boolean isCellEditable(int r, int c)
        {
            return false;
        }
    }
    );
    jt_ordine_ins.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_ordine_ins.setRowHeight(25);
    jScrollPane2.setViewportView(jt_ordine_ins);

    javax.swing.GroupLayout jp_ordine_insLayout = new javax.swing.GroupLayout(jp_ordine_ins);
    jp_ordine_ins.setLayout(jp_ordine_insLayout);
    jp_ordine_insLayout.setHorizontalGroup(
        jp_ordine_insLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
    );
    jp_ordine_insLayout.setVerticalGroup(
        jp_ordine_insLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 205, Short.MAX_VALUE)
    );

    jb_invio_mail.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
    jb_invio_mail.setText("INVIA MAIL ORDINE");
    jb_invio_mail.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mousePressed(java.awt.event.MouseEvent evt) {
            jb_invio_mailMousePressed(evt);
        }
    });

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
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 135, Short.MAX_VALUE)
                    .addComponent(jl_fornitore, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(132, 132, 132))
                .addComponent(jp_search_prod, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jp_ordine_ins, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jl_fornitore1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE))
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_invio_mail, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
            .addComponent(jp_search_prod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jb_invio_mail, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(18, 18, 18)
            .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
            .addComponent(jp_ordine_ins, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(18, 18, 18)
            .addComponent(jl_fornitore1)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(18, 18, 18)
            .addComponent(jl_id_ordine)
            .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

	String s_colorante = jt_coloranti.getValueAt(jt_coloranti.getSelectedRow(), 0).toString();

	System.out.println(s_colorante);

	if (!b_check_inserimento_primo)
	    i_procedi_inserimento = checkSameFornitore();

	if (i_procedi_inserimento == 1)
	{
	    System.out.println("prodotto qta_" + (String) jtf_qta.getText() + "_");
	    int i_qta = 0;

	    if (jtf_qta.getText().trim().length() == 0)
		b_check_peso = false;
	    else
	    {
		try
		{
		    i_qta = Integer.parseInt((String) jtf_qta.getText());

		    if (i_qta == 0)
			b_check_peso = false;
		}
		catch (java.lang.NumberFormatException ex)
		{
		    b_check_peso = false;
		    b_check_inserimento_primo = false;
		}
	    }

	    if (b_check_inserimento && b_check_inserimento_primo && b_check_peso)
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
			    + "id_prodotto, qta_ordine, data_ordine, id) VALUES ('"
			    + s_colorante + "', " + i_qta + ",'"
			    + met.getTimestampNow("all") + "'," + i_id + ")";

		    System.out.println(s_insert_first_prodotto);

		    conPG.update(s_insert_first_prodotto);

		    // fornitore
		    Vector v_par_fornitore = new Vector();
		    v_par_fornitore.add("fornitore");
		    v_par_fornitore.add("email");
		    String s_fornitore
			    = "SELECT fornitore, email  "
			    + " from archivio_prodotti ap, fornitore f "
			    + " where ap.fornitore = f.nome and "
			    + " ap.codice = '" + s_colorante + "'";

		    System.out.println(s_fornitore);

		    Vector v_res_for = conPG.getResult(s_fornitore, v_par_fornitore);

		    ht_fornitore = (Hashtable) v_res_for.get(0);

		    conPG.close();
		}
		catch (SQLException ex)
		{
		    System.out.println(ex.getMessage());
		}
		catch (java.lang.ArrayIndexOutOfBoundsException e)
		{

		}
		catch (java.lang.NullPointerException ex)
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
	    else if (!b_check_inserimento_primo & b_check_inserimento && b_check_peso)
	    {
		ConnessionePG conPG;
		try
		{
		    conPG = new ConnessionePG(dbTifas);
		    String s_insert_first_prodotto = "INSERT INTO prodotti_ordine ("
			    + "id_prodotto, qta_ordine, data_ordine, id) VALUES ('"
			    + s_colorante + "', " + i_qta + ",'"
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
	    else if (!b_check_peso)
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
	String codice_prodotto = jt_coloranti.getValueAt(jt_coloranti.getSelectedRow(), 0).toString();
	System.out.println("codice_prodotto " + codice_prodotto);
	Prodotto p = lp.getProdottoByCodice(codice_prodotto);

	if (p == null)
	    return -1;
	else
	{
	    ArrayList<Prodotto> al_prodotti_ordine = new ArrayList<>();
	    boolean ok_fornitori = true;

	    for (int i = 0; i < jt_ordine_ins.getRowCount(); i++)
	    {
		String codice_prodotto_search = jt_ordine_ins.getValueAt(i, 0).toString();
		
		al_prodotti_ordine.add(lp.getProdottoByCodice(codice_prodotto_search));
	    }

	    for (Prodotto pr : al_prodotti_ordine)
		if (pr != null && !p.getFornitore().equals(pr.getFornitore()))
		{
		    ok_fornitori = false;
		    break;
		}

	    if (ok_fornitori)
		return 1;
	}

	return 0;
    }

    private void jt_colorantiMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jt_colorantiMousePressed
    {//GEN-HEADEREND:event_jt_colorantiMousePressed
        
    }//GEN-LAST:event_jt_colorantiMousePressed

    private void jb_invio_mailMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_invio_mailMousePressed
    {//GEN-HEADEREND:event_jb_invio_mailMousePressed
        if (jt_ordine_ins.getRowCount() == 0)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Non è possibile inviare la mail dell'ordine.\n"
			    + "Non è stato inserito nessun prodotto da ordinare",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    
	    return;
	}
	
	Vector v_ordine = new Vector();
	
	for (int i = 0; i < jt_ordine_ins.getRowCount(); i++)
	{
	    String nome = jt_ordine_ins.getValueAt(i, 1).toString();
	    String qta = jt_ordine_ins.getValueAt(i, 2).toString();
	    String s = nome + " " + qta + " Kg.";

	    v_ordine.add(s);
	}
	
	try
	{
	    invioemail mail = new invioemail(v_ordine, this.ht_fornitore, this.i_id, this.jta_note.getText());
	    
	    if (mail.mailInviata() == true)
	      dispose();	    
	}
	catch (MessagingException ex)
	{
	    System.out.println("Error " + ex.getMessage());
	}
    }//GEN-LAST:event_jb_invio_mailMousePressed

    public void colorantiOrdinati()
    {
	try
	{
	    Vector v_par = new Vector();
	    v_par.add("nome");
	    v_par.add("qta");
	    v_par.add("codice");

	    String s_sql = "SELECT nome, qta_ordine, codice "
		    + " from archivio_prodotti a, prodotti_ordine o  "
		    + " where a.codice = o.id_prodotto "
		    + " and o.id = " + i_id;

	    System.out.println(s_sql);

	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_res = conPG.getResult(s_sql, v_par);

	    System.out.println(v_res.size() + " " + s_sql);
	    conPG.close();

	    if (v_res.size() >= 0)
	    {
		clearTable(jt_ordine_ins);
		
		DefaultTableModel dtm = (DefaultTableModel)jt_ordine_ins.getModel();
		
		for (int i = 0; i < v_res.size(); i++)
		{
		    Hashtable ht_temp = (Hashtable) v_res.get(i);
		    Vector v_row = new Vector();
		    
		    v_row.add(ht_temp.get("codice"));
		    v_row.add(ht_temp.get("nome"));
		    v_row.add(ht_temp.get("qta"));
		    
		    dtm.addRow(v_row);
		}
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    System.out.println("SQL");
	}
    }

    public void ricercaColorante(String s)
    {
	Vector v_res = lp.getProdottiRicerca(s, true);
	
	clearTable(jt_coloranti);

	if (v_res.size() >= 0)
	{
	    DefaultTableModel dtm = (DefaultTableModel)jt_coloranti.getModel();
	    
	    for (int i = 0; i < v_res.size(); i++)
	    {
		Prodotto p = (Prodotto) v_res.get(i);
		Vector v_row = new Vector();
		
		v_row.add(p.getCodice());
		v_row.add(p.getNome());
		v_row.add(p.getFornitore());

		dtm.addRow(v_row);
	    }
	}
    }
    
    private void clearTable(JTable jt)
    {
	DefaultTableModel dm = (DefaultTableModel)jt.getModel();
	int rowCount = dm.getRowCount();
	
	for (int i = rowCount - 1; i >= 0; i--) 
	    dm.removeRow(i);	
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
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JButton jb_invio_mail;
    private javax.swing.JLabel jl_fornitore;
    private javax.swing.JLabel jl_fornitore1;
    private javax.swing.JLabel jl_id_ordine;
    private javax.swing.JPanel jp_ordine_ins;
    private javax.swing.JPanel jp_search_prod;
    private javax.swing.JTable jt_coloranti;
    private javax.swing.JTable jt_ordine_ins;
    private javax.swing.JTextArea jta_note;
    private javax.swing.JTextField jtf_nome;
    private javax.swing.JTextField jtf_qta;
    // End of variables declaration//GEN-END:variables
}