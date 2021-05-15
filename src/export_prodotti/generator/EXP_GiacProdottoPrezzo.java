package export_prodotti.generator;

public class EXP_GiacProdottoPrezzo
{
	private String lotto = "";
	private String codFornitore = "";
	private double qtaArrivo= 0d;
	private double costoKg = 0d;
	private double giacFinale = 0d;
	
	public String getLotto()
	{
		return lotto;
	}
	
	public void setLotto(String lotto)
	{
		this.lotto = lotto;
	}
	
	public String getCodFornitore()
	{
		return codFornitore;
	}
	
	public void setCodFornitore(String codFornitore)
	{
		this.codFornitore = codFornitore;
	}
	
	public double getQtaArrivo()
	{
		return qtaArrivo;
	}
	
	public void setQtaArrivo(double qtaArrivo)
	{
		this.qtaArrivo = qtaArrivo;
	}
	
	public double getCostoKg()
	{
		return costoKg;
	}
	
	public void setCostoKg(double costoKg)
	{
		this.costoKg = costoKg;
	}
	
	public double getGiacFinale()
	{
		return giacFinale;
	}
	
	public void setGiacFinale(double giacFinale)
	{
		this.giacFinale = giacFinale;
	}
}