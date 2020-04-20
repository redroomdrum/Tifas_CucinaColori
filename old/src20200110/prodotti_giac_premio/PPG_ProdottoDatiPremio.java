package prodotti_giac_premio;

import java.util.TreeMap;

/**
 *
 * @author t.bernasconi
 */
public class PPG_ProdottoDatiPremio 
{
    private String codice = "";
    private String nome = "";
    private String fornitore = "";
    private String statoFisico = "";
    private int premio = -1;
    private TreeMap<String, Integer> tmGiacenzaMese = new TreeMap<>();
    private TreeMap<String, Integer> tmArriviMese = new TreeMap<>();

    public String getCodice()
    {
	return codice;
    }

    public void setCodice(String codice)
    {
	this.codice = codice;
    }

    public String getNome()
    {
	return nome;
    }

    public void setNome(String nome)
    {
	this.nome = nome;
    }

    public TreeMap<String, Integer> getTmGiacenzaMese()
    {
	return tmGiacenzaMese;
    }

    public TreeMap<String, Integer> getTmArriviMese()
    {
	return tmArriviMese;
    }
    
    public void addArrivo(String d, int g)
    {
	tmArriviMese.put(d, g);
    }
    
    public void addGiacenza(String d, int g)
    {
	tmGiacenzaMese.put(d, g);
    }
   
    public String getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore = fornitore;
    }

    public String getStatoFisico()
    {
	return statoFisico;
    }

    public void setStatoFisico(String statoFisico)
    {
	this.statoFisico = statoFisico;
    }

    public int getPremio()
    {
	return premio;
    }

    public void setPremio(int premio)
    {
	this.premio = premio;
    }
}