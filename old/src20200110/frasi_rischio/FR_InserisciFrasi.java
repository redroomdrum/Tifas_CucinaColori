package frasi_rischio;

import cucinacolorigestione.ListaProdotti;
import fornitore.FornitoreProdotto;
import fornitore.FornitoreSing;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.WindowConstants;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class FR_InserisciFrasi extends javax.swing.JFrame
{
    public FR_InserisciFrasi(String s_codice_prodotto, String s_codice_fornitore)
    {
	initComponents();
	
	this.codice_prodotto = s_codice_prodotto;
	this.codice_fornitore = s_codice_fornitore;
	
	FornitoreProdotto p = FornitoreSing.getInstance().getProdottoByCodici(codice_prodotto, codice_fornitore);
	
	jl_prodotto.setText("Prodotto: " + p.getCodiceProdotto()+ " - " + p.getNomeProdotto());
	
	loadTable("");
	
	met.centerFrame(this);
	this.setVisible(true);
    }
    
    private void loadTable(String filtro)
    {
	tm_lista_frasi = fr_sing.getListaFrasi();
	al_frasi_prodotto = fr_sing.getListaFrasiByCodici(codice_prodotto, codice_fornitore);
	
	addCodiceSelezionatio(jt_frasiH);
	addCodiceSelezionatio(jt_frasiP);
	addCodiceSelezionatio(jt_frasiEUH);
	
	for (String s : al_codici_sel)
	{
	    for (int i = 0; i < jt_frasiH.getRowCount(); i++)
	    {
		String codice = jt_frasiH.getValueAt(i, 0).toString();
		
		if (codice.equals(s))
		    jt_frasiH.setValueAt(true, i, 2);
	    }
	    
	    for (int i = 0; i < jt_frasiP.getRowCount(); i++)
	    {
		String codice = jt_frasiP.getValueAt(i, 0).toString();
		
		if (codice.equals(s))
		    jt_frasiP.setValueAt(true, i, 2);
	    }
	    
	    for (int i = 0; i < jt_frasiEUH.getRowCount(); i++)
	    {
		String codice = jt_frasiEUH.getValueAt(i, 0).toString();
		
		if (codice.equals(s))
		    jt_frasiEUH.setValueAt(true, i, 2);
	    }
	}
	
	jt_frasiH = setTableData(jsp_frasiH, tm_lista_frasi.getOrDefault("frase H", new ArrayList<FR_Frasi>()), filtro);
	jt_frasiP = setTableData(jsp_frasiP, tm_lista_frasi.getOrDefault("frase P", new ArrayList<FR_Frasi>()), filtro);
	jt_frasiEUH = setTableData(jsp_frasiEUH, tm_lista_frasi.getOrDefault("frase EUH", new ArrayList<FR_Frasi>()), filtro);
	setTableMain(jt_frasiH);
	setTableMain(jt_frasiP);
	setTableMain(jt_frasiEUH);	
	
	addCodiceSelezionatio(jt_frasiH);
	addCodiceSelezionatio(jt_frasiP);
	addCodiceSelezionatio(jt_frasiEUH);
	
	jt_frasiH.addMouseListener(new MouseListener()
	{
	    @Override
	    public void mouseClicked(MouseEvent e)
	    {
		addCodiceSelezionatio(jt_frasiH);
	    }

	    @Override
	    public void mousePressed(MouseEvent e) {}

	    @Override
	    public void mouseReleased(MouseEvent e) {}

	    @Override
	    public void mouseEntered(MouseEvent e) {}

	    @Override
	    public void mouseExited(MouseEvent e) {}
	});
	
	jt_frasiP.addMouseListener(new MouseListener()
	{
	    @Override
	    public void mouseClicked(MouseEvent e)
	    {
		addCodiceSelezionatio(jt_frasiP);
	    }

	    @Override
	    public void mousePressed(MouseEvent e) {}

	    @Override
	    public void mouseReleased(MouseEvent e) {}

	    @Override
	    public void mouseEntered(MouseEvent e) {}

	    @Override
	    public void mouseExited(MouseEvent e) {}
	});
	
	jt_frasiEUH.addMouseListener(new MouseListener()
	{
	    @Override
	    public void mouseClicked(MouseEvent e)
	    {
		addCodiceSelezionatio(jt_frasiEUH);
	    }

	    @Override
	    public void mousePressed(MouseEvent e) {}

	    @Override
	    public void mouseReleased(MouseEvent e) {}

	    @Override
	    public void mouseEntered(MouseEvent e) {}

	    @Override
	    public void mouseExited(MouseEvent e) {}
	});
	
	for (String s : al_codici_sel)
	{
	    for (int i = 0; i < jt_frasiH.getRowCount(); i++)
	    {
		String codice = jt_frasiH.getValueAt(i, 0).toString();
		
		if (codice.equals(s))
		    jt_frasiH.setValueAt(true, i, 2);
	    }
	    
	    for (int i = 0; i < jt_frasiP.getRowCount(); i++)
	    {
		String codice = jt_frasiP.getValueAt(i, 0).toString();
		
		if (codice.equals(s))
		    jt_frasiP.setValueAt(true, i, 2);
	    }
	    
	    for (int i = 0; i < jt_frasiEUH.getRowCount(); i++)
	    {
		String codice = jt_frasiEUH.getValueAt(i, 0).toString();
		
		if (codice.equals(s))
		    jt_frasiEUH.setValueAt(true, i, 2);
	    }
	}
    }
    
    private void setTableMain(JTable jt)
    {
	int dim_codice = 230;
	int dim_nota = 630;
	int dim_cbox = 50;
	Font font_table = new Font("Verdana", Font.PLAIN, 14);
	
	jt.setFont(font_table);
		
	met.setLarghezzaColonna(jt, dim_codice, "Codice");
	met.setLarghezzaColonna(jt, dim_nota, "Nota");
	met.setLarghezzaColonna(jt, dim_cbox, "");
	
	updateRowHeights(jt);
    }
    
    private void updateRowHeights(JTable table)
    {
	for (int row = 0; row < table.getRowCount(); row++)
	{
	    int rowHeight = table.getRowHeight();

	    for (int column = 0; column < table.getColumnCount(); column++)
	    {
		Component comp = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
		
		rowHeight = Math.max(rowHeight, comp.getPreferredSize().height) + 5;
	    }

	    table.setRowHeight(row, rowHeight);
	}
    }
    
    private JTable setTableData(JScrollPane jsp, ArrayList<FR_Frasi> al_frasi, String filtro)
    {
	FR_TableModel model = new FR_TableModel();
	ArrayList<FR_Frasi> al_frasi_filtro = fr_sing.filtraFrasi(al_frasi, filtro);
	
	for (FR_Frasi frase : al_frasi_filtro)
	{
	    Vector v_row = new Vector();
	    String nota = "<html>";
	    ArrayList<String> al_note = met.splitLineText(frase.getNota(), 82);
	    
	    nota += String.join("<br/>", al_note) + "</html>";
	    
	    v_row.add(frase.getCodice());	    
	    v_row.add(nota);
	    v_row.add(isFraseAlreadyPresent(frase.getCodice()));
	    
	    model.addRow(v_row);
	}
	
	JTable jt = new JTable(model);
	
	jsp.getViewport().add(jt);
	
	return jt;
    }
    
    private boolean isFraseAlreadyPresent(String codice_frase)
    {
	for (FR_Frasi frase : al_frasi_prodotto)
	    if (frase.getCodice().equals(codice_frase))
		return true;
	
	return false;
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jtp_frasi = new JTabbedPane();
        jp_frasiH = new JPanel();
        jsp_frasiH = new JScrollPane();
        jp_frasiP = new JPanel();
        jsp_frasiP = new JScrollPane();
        jp_frasiEUH = new JPanel();
        jsp_frasiEUH = new JScrollPane();
        jp_title = new JPanel();
        jl_title = new JLabel();
        jl_prodotto = new JLabel();
        jp_title1 = new JPanel();
        jLabel1 = new JLabel();
        jtf_search = new JTextField();
        jb_inserisci = new JButton();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new Dimension(1000, 750));
        setMinimumSize(new Dimension(1000, 750));
        setPreferredSize(new Dimension(1000, 750));
        setResizable(false);

        jtp_frasi.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0)));

        GroupLayout jp_frasiHLayout = new GroupLayout(jp_frasiH);
        jp_frasiH.setLayout(jp_frasiHLayout);
        jp_frasiHLayout.setHorizontalGroup(jp_frasiHLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_frasiHLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jsp_frasiH, GroupLayout.DEFAULT_SIZE, 953, Short.MAX_VALUE)
                .addContainerGap())
        );
        jp_frasiHLayout.setVerticalGroup(jp_frasiHLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_frasiHLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jsp_frasiH, GroupLayout.DEFAULT_SIZE, 512, Short.MAX_VALUE)
                .addContainerGap())
        );

        jtp_frasi.addTab("Frasi H", jp_frasiH);

        GroupLayout jp_frasiPLayout = new GroupLayout(jp_frasiP);
        jp_frasiP.setLayout(jp_frasiPLayout);
        jp_frasiPLayout.setHorizontalGroup(jp_frasiPLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_frasiPLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jsp_frasiP, GroupLayout.DEFAULT_SIZE, 953, Short.MAX_VALUE)
                .addContainerGap())
        );
        jp_frasiPLayout.setVerticalGroup(jp_frasiPLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_frasiPLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jsp_frasiP, GroupLayout.DEFAULT_SIZE, 512, Short.MAX_VALUE)
                .addContainerGap())
        );

        jtp_frasi.addTab("Frasi P", jp_frasiP);

        GroupLayout jp_frasiEUHLayout = new GroupLayout(jp_frasiEUH);
        jp_frasiEUH.setLayout(jp_frasiEUHLayout);
        jp_frasiEUHLayout.setHorizontalGroup(jp_frasiEUHLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_frasiEUHLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jsp_frasiEUH, GroupLayout.DEFAULT_SIZE, 953, Short.MAX_VALUE)
                .addContainerGap())
        );
        jp_frasiEUHLayout.setVerticalGroup(jp_frasiEUHLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_frasiEUHLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jsp_frasiEUH, GroupLayout.DEFAULT_SIZE, 512, Short.MAX_VALUE)
                .addContainerGap())
        );

        jtp_frasi.addTab("Frasi EUH", jp_frasiEUH);

        jp_title.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0)));
        jp_title.setMaximumSize(new Dimension(500, 81));
        jp_title.setMinimumSize(new Dimension(500, 81));
        jp_title.setPreferredSize(new Dimension(500, 81));

        jl_title.setFont(new Font("Verdana", 1, 16)); // NOI18N
        jl_title.setText("Inserimento frasi rischio");
        jl_title.setToolTipText("");

        jl_prodotto.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jl_prodotto.setText("Prodotto:");

        GroupLayout jp_titleLayout = new GroupLayout(jp_title);
        jp_title.setLayout(jp_titleLayout);
        jp_titleLayout.setHorizontalGroup(jp_titleLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_titleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_titleLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jl_title)
                    .addComponent(jl_prodotto))
                .addContainerGap(276, Short.MAX_VALUE))
        );
        jp_titleLayout.setVerticalGroup(jp_titleLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_titleLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jl_title)
                .addGap(18, 18, 18)
                .addComponent(jl_prodotto)
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jp_title1.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0)));
        jp_title1.setPreferredSize(new Dimension(500, 81));

        jLabel1.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel1.setText("Cerca frase:");

        jtf_search.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jtf_search.addKeyListener(new KeyAdapter()
        {
            public void keyReleased(KeyEvent evt)
            {
                jtf_searchKeyReleased(evt);
            }
        });

        jb_inserisci.setFont(new Font("Verdana", 1, 14)); // NOI18N
        jb_inserisci.setText("SALVA");
        jb_inserisci.addMouseListener(new MouseAdapter()
        {
            public void mousePressed(MouseEvent evt)
            {
                jb_inserisciMousePressed(evt);
            }
        });

        GroupLayout jp_title1Layout = new GroupLayout(jp_title1);
        jp_title1.setLayout(jp_title1Layout);
        jp_title1Layout.setHorizontalGroup(jp_title1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(GroupLayout.Alignment.TRAILING, jp_title1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_title1Layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                    .addGroup(jp_title1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jb_inserisci, GroupLayout.PREFERRED_SIZE, 142, GroupLayout.PREFERRED_SIZE))
                    .addGroup(jp_title1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jtf_search)))
                .addContainerGap())
        );
        jp_title1Layout.setVerticalGroup(jp_title1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jp_title1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_title1Layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                    .addComponent(jtf_search)
                    .addComponent(jLabel1, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jb_inserisci)
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jtp_frasi)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jp_title, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jp_title1, GroupLayout.DEFAULT_SIZE, 462, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jp_title, GroupLayout.DEFAULT_SIZE, 96, Short.MAX_VALUE)
                    .addComponent(jp_title1, GroupLayout.DEFAULT_SIZE, 96, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jtp_frasi, GroupLayout.PREFERRED_SIZE, 564, GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_inserisciMousePressed(MouseEvent evt)//GEN-FIRST:event_jb_inserisciMousePressed
    {//GEN-HEADEREND:event_jb_inserisciMousePressed
	ArrayList<String> al_insert = new ArrayList<>();
	ArrayList<String> al_delete = new ArrayList<>();
	
	for (String s : al_codici_sel)
	{
	    String s_insert = "INSERT INTO prodotti2frasi "
                    + " (codice_prodotto, codice_fornitore, valore) "
		    + "VALUES ('" + codice_prodotto + "', '" + codice_fornitore + "','" + s + "') "
		    + "ON CONFLICT (codice_prodotto, codice_fornitore, valore) DO NOTHING";
	    
	    al_insert.add(s_insert);
	}
	
	for (Map.Entry<String, ArrayList<FR_Frasi>> entry : tm_lista_frasi.entrySet())
	{
	    ArrayList<FR_Frasi> al_frasi = entry.getValue();
	    
	    for (FR_Frasi frase : al_frasi)
		if (!al_codici_sel.contains(frase.getCodice()))
		    al_delete.add(frase.getCodice());
	}
	
	String s_delete = "DELETE FROM prodotti2frasi "
		+ "WHERE codice_prodotto = '" + codice_prodotto + "' "
                + " AND codice_fornitore = '" + codice_fornitore + "'";
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    
	    con.update(s_delete);
	    
	    for (String s : al_insert)
		con.update(s);
	    
	    con.close();
	    
	    JOptionPane.showMessageDialog(this, 
		    "Frasi di rischio inserite correttamente",
		    "",
		    JOptionPane.INFORMATION_MESSAGE);
	
	    fr_sing.reload();
	    fr_sing = FR_Sing.getInstance();
	    
	    loadTable("");
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    JOptionPane.showMessageDialog(this, 
		    "Si è verificato un errore durante l'inserimento delle frasi di rischio",
		    "Errore",
		    JOptionPane.ERROR_MESSAGE);
	}
    }//GEN-LAST:event_jb_inserisciMousePressed
    
    private void jtf_searchKeyReleased(KeyEvent evt)//GEN-FIRST:event_jtf_searchKeyReleased
    {//GEN-HEADEREND:event_jtf_searchKeyReleased
	loadTable(jtf_search.getText());
    }//GEN-LAST:event_jtf_searchKeyReleased

    private void addCodiceSelezionatio(JTable jt)
    {
        if (jt != null)
            for (int i = 0; i < jt.getRowCount(); i++)
            {
                String codice = jt.getValueAt(i, 0).toString();
                boolean sel = Boolean.parseBoolean(jt.getValueAt(i, 2).toString());

                if (sel)
                {
                    if (!al_codici_sel.contains(codice))
                        al_codici_sel.add(codice);
                }
                else 
                {
                    if (al_codici_sel.contains(codice))
                        al_codici_sel.remove(codice);
                }
            }
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JLabel jLabel1;
    private JButton jb_inserisci;
    private JLabel jl_prodotto;
    private JLabel jl_title;
    private JPanel jp_frasiEUH;
    private JPanel jp_frasiH;
    private JPanel jp_frasiP;
    private JPanel jp_title;
    private JPanel jp_title1;
    private JScrollPane jsp_frasiEUH;
    private JScrollPane jsp_frasiH;
    private JScrollPane jsp_frasiP;
    private JTextField jtf_search;
    private JTabbedPane jtp_frasi;
    // End of variables declaration//GEN-END:variables

    private FR_Sing fr_sing = FR_Sing.getInstance();
    private ListaProdotti lp = ListaProdotti.getIstance();
    private String codice_prodotto = "";
    private String codice_fornitore = "";
    private Metodi met = new Metodi();
    private TreeMap<String, ArrayList<FR_Frasi>> tm_lista_frasi = new TreeMap<>();
    private ArrayList<FR_Frasi> al_frasi_prodotto = new ArrayList<>();
    private JTable jt_frasiH = null;
    private JTable jt_frasiP = null;
    private JTable jt_frasiEUH = null;
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private ArrayList<String> al_codici_sel = new ArrayList<>();
}