package prodotti_giac_premio.beans;

import java.time.LocalDateTime;

public class PPG_GiacData
{
	private LocalDateTime tsInserimento = null;
	private Double giacenza = 0d;
	
	public LocalDateTime getTsInserimento()
	{
		return tsInserimento;
	}
	
	public void setTsInserimento(LocalDateTime tsInserimento)
	{
		this.tsInserimento = tsInserimento;
	}
	
	public Double getGiacenza()
	{
		return giacenza;
	}
	
	public void setGiacenza(Double giacenza)
	{
		this.giacenza = giacenza;
	}
}