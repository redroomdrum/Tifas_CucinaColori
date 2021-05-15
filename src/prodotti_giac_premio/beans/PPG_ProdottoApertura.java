package prodotti_giac_premio.beans;

public class PPG_ProdottoApertura
{
	private String codiceProdotto = "";
	private String codiceFornitore = "";
	private String lotto = "";
	private Double qta = 0d;
	
	public String getCodiceProdotto()
	{
		return codiceProdotto;
	}
	
	public void setCodiceProdotto(String codiceProdotto)
	{
		this.codiceProdotto = codiceProdotto;
	}
	
	public String getCodiceFornitore()
	{
		return codiceFornitore;
	}
	
	public void setCodiceFornitore(String codiceFornitore)
	{
		this.codiceFornitore = codiceFornitore;
	}
	
	public Double getQta()
	{
		return qta;
	}
	
	public void setQta(Double qta)
	{
		this.qta = qta;
	}
	
	public String getLotto()
	{
		return lotto;
	}
	
	public void setLotto(String lotto)
	{
		this.lotto = lotto;
	}
}