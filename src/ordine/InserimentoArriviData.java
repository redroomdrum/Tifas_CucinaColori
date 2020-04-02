package ordine;

import java.time.LocalDate;
import java.util.ArrayList;

public class InserimentoArriviData
{
    private int idOrdine = -1;
    private LocalDate dataOrdine = null;
    private ArrayList<InserimentoArriviProdotto> al_prodotti = new ArrayList<>();

    public int getIdOrdine()
    {
	return idOrdine;
    }

    public void setIdOrdine(int idOrdine)
    {
	this.idOrdine = idOrdine;
    }

    public ArrayList<InserimentoArriviProdotto> getListaProdotti()
    {
	return al_prodotti;
    }

    public void addProdotto(InserimentoArriviProdotto ordiniProdotto)
    {
	al_prodotti.add(ordiniProdotto);
    }

    public void setListaProdotti(ArrayList<InserimentoArriviProdotto> al_prodotti)
    {
	this.al_prodotti = al_prodotti;
    }

    public LocalDate getDataOrdine()
    {
	return dataOrdine;
    }

    public void setDataOrdine(LocalDate dataOrdine)
    {
	this.dataOrdine = dataOrdine;
    }
}
