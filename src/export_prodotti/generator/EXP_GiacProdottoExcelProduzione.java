package export_prodotti.generator;

/**
 * @author t.bernasconi
 */
public class EXP_GiacProdottoExcelProduzione
{
	private String codice = "";
	private String nome = "";
	private String fornitore = "";
	private double qta = 0;
	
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
	
	public double getQta()
	{
		return qta;
	}
	
	public void setQta(double qta)
	{
		this.qta = qta;
	}
}