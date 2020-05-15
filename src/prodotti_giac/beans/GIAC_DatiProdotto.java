package prodotti_giac.beans;

/**
 * @author t.bernasconi
 */
public class GIAC_DatiProdotto
{
	private String codice = "";
	private String nome = "";
	private String fornitore = "";
	private double qtaUsata = 0;
	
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
	
	public String getFornitore()
	{
		return fornitore;
	}
	
	public void setFornitore(String fornitore)
	{
		this.fornitore = fornitore;
	}
	
	public double getQtaUsata()
	{
		return qtaUsata;
	}
	
	public void setQtaUsata(double qtaUsata)
	{
		this.qtaUsata = qtaUsata;
	}
}