package cucinacolorigestione;

import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import my.metodi.*;

/**
 *
 * @author Paolo
 */
public class ordini extends javax.swing.JFrame
{
    public ordini()
    {
	initComponents();
	met.centerFrame(this);
	this.setVisible(true);
	getListaOrdini();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jl_ordine = new javax.swing.JList();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestione Ordini");
        setMinimumSize(new java.awt.Dimension(1000, 600));
        setResizable(false);

        jl_ordine.setFont(new java.awt.Font("Monospaced", 0, 16)); // NOI18N
        jl_ordine.setModel(new javax.swing.AbstractListModel() {
            String[] strings = {  };
            public int getSize() { return strings.length; }
            public Object getElementAt(int i) { return strings[i]; }
        });
        jl_ordine.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jl_ordineMousePressed(evt);
            }
        });
        jScrollPane1.setViewportView(jl_ordine);

        jButton1.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton1.setText("Nuovo");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton1MousePressed(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton2.setText("Elimina");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton2MousePressed(evt);
            }
        });

        jButton3.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton3.setText("Aggiorna");
        jButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton3MousePressed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 986, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 409, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton3)
                .addContainerGap(70, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MousePressed
	// TODO add your handling code here:
	ordine_crea c = new ordine_crea(0, false);

    }//GEN-LAST:event_jButton1MousePressed

    private void jButton2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MousePressed
	// TODO add your handling code here:

	String s = (String) JOptionPane.showInputDialog(
		this,
		"Inserisci l'ordine da elminare",
		"Cancellazione Ordine",
		JOptionPane.PLAIN_MESSAGE,
		null,
		null,
		null);

	ConnessionePG conPG;

	try
	{
	    conPG = new ConnessionePG(dbTifas);

	    String s_select = "SELECT * FROM prodotti_in "
		    + " WHERE id_ordine = " + s;

	    Vector v_par = new Vector();
	    v_par.add("id_ordine");

	    Vector v_res = conPG.getResult(s_select, v_par);

	    if (v_res.size() == 0)
	    {
		String s_delete = "DELETE FROM prodotti_ordine "
			+ "WHERE id = " + s;
		conPG.update(s_delete);

		JOptionPane.showMessageDialog(this,
			"L'ordine è stato cancellato correttamente.\n"
			+ "Se è già stata spedita la mail al fornitore, contattarlo\n"
			+ "e avvisarlo della cancellazione di quest'ordine.");
	    }
	    else
	    {
		JOptionPane.showMessageDialog(this,
			"Non è possibile cancellare l'ordine numero: " + s
			+ "\nperchè è stato già registrato un suo arrivo.",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
	    }

	    conPG.close();
	}
	catch (SQLException ex)
	{
	    Logger.getLogger(ordini.class.getName()).log(Level.SEVERE, null, ex);
	}

	getListaOrdini();

    }//GEN-LAST:event_jButton2MousePressed

    private void jButton3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MousePressed
	// TODO add your handling code here:
	getListaOrdini();
    }//GEN-LAST:event_jButton3MousePressed

    private void jl_ordineMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jl_ordineMousePressed
	// TODO add your handling code here:
	ins_arrivi a = new ins_arrivi(((String) jl_ordine.getSelectedValue()).split(" ")[0]);
    }//GEN-LAST:event_jl_ordineMousePressed

    public void getListaOrdini()
    {
	try
	{
	    Vector v_par = new Vector();
	    v_par.add("id");
	    v_par.add("nome");
	    v_par.add("fornitore");
	    v_par.add("data");
	    v_par.add("qta ordine");
	    v_par.add("qta arrivo");

	    String s_sql = " SELECT  po.id, ap.nome, f.nome, "
		    + " po.data_ordine, po.qta_ordine, "
		    + " SUM(pi.numero_lotti * pi.peso_lotto) "
		    + " FROM prodotti_ordine po "
		    + " LEFT JOIN prodotti_in pi "
		    + " ON pi.codice_prodotto = po.id_prodotto "
		    + " AND po.id = pi.id_ordine "
		    + " AND pi.codice_fornitore = po.codice_fornitore "
		    + " INNER JOIN archivio_prodotti ap ON ap.codice = po.id_prodotto "
		    + " INNER JOIN archivio_prodotti2fornitore ap2f ON ap2f.codice_prodotto = ap.codice "
		    + " AND ap2f.codice_fornitore = po.codice_fornitore "
		    + " INNER JOIN fornitore f  ON ap2f.codice_fornitore = f.codice "
		    + " WHERE po.stato = 't' "
		    + " GROUP BY po.id, po.id_prodotto,po.qta_ordine,po.qta_arrivo,  "
		    + "ap.nome,po.data_ordine,f.nome"
		    + " HAVING SUM(pi.numero_lotti * pi.peso_lotto) IS NULL OR "
		    + " SUM(pi.numero_lotti * pi.peso_lotto) <> po.qta_ordine "
		    + " ORDER BY po.id DESC";

	    System.out.println(s_sql);

	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_res = conPG.getResult(s_sql, v_par);

	    System.out.println(v_res.size() + " " + s_sql);
	    conPG.close();
	    Vector v_result_stringhe = new Vector();

	    if (v_res.size() >= 0)
	    {

		for (int i = 0; i < v_res.size(); i++)
		{

		    Hashtable ht_temp = (Hashtable) v_res.get(i);

		    String s_qta_a = (String) ht_temp.get("qta arrivo");
		    if (s_qta_a == null || s_qta_a.equals("") == true)
		    {
			s_qta_a = "0";
		    }

		    String s_temp
			    = (String) ht_temp.get("id") + "///"
			    + (String) ht_temp.get("nome") + "///"
			    + (String) ht_temp.get("fornitore") + "///"
			    + (String) ht_temp.get("qta ordine") + " Kg///"
			    + s_qta_a + " Kg///"
			    + (String) ht_temp.get("data") + "";

		    v_result_stringhe.add(s_temp);
		}

		final Vector v_lista_all = met.allineaAuto(v_result_stringhe, 4);

		jl_ordine.removeAll();
		jl_ordine.setModel(new javax.swing.AbstractListModel()
		{
		    String[] sa_search = allineaVisore(v_lista_all);

		    public int getSize()
		    {
			return sa_search.length;
		    }

		    public Object getElementAt(int i)
		    {
			return sa_search[i];
		    }
		});
	    }

	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    System.out.println("SQL");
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

    private MetodiAS metAS = new MetodiAS();
    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JList jl_ordine;
    // End of variables declaration//GEN-END:variables
}