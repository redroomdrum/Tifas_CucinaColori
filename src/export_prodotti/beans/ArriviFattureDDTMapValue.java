package export_prodotti.beans;

public class ArriviFattureDDTMapValue
{
	private String codiceProdotto = "";
	private String nomeProdotto = "";
	private Integer qta = null;
	private Double prezzo = null;
	
	public String getCodiceProdotto()
	{
		return codiceProdotto;
	}
	
	public void setCodiceProdotto(String codiceProdotto)
	{
		this.codiceProdotto = codiceProdotto;
	}
	
	public String getNomeProdotto()
	{
		return nomeProdotto;
	}
	
	public void setNomeProdotto(String nomeProdotto)
	{
		this.nomeProdotto = nomeProdotto;
	}
	
	public Integer getQta()
	{
		return qta;
	}
	
	public void setQta(Integer qta)
	{
		this.qta = qta;
	}
	
	public Double getPrezzo()
	{
		return prezzo;
	}
	
	public void setPrezzo(Double prezzo)
	{
		this.prezzo = prezzo;
	}
}
