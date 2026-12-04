package com.trash2cash.material;

import com.trash2cash.model.ValueRange;

public class ElectronicWaste extends WasteMaterial {

    public ElectronicWaste() {
        super("Electronic waste");
    }

    @Override
    public boolean isGenerallyRecyclable() { return true; }   // but only through special drop-off

    @Override
    public String getRecyclingInstructions() {
        return "Wipe personal data first. Take it to an e-waste collection point "
             + "or an authorized recycler, not the regular recycling bin.";
    }

    @Override
    public String getDisposalGuidance() {
        return "Do not put electronics in regular trash. Remove batteries only if you "
             + "can do so safely, and bring the item to an e-waste collection point.";
    }

    @Override
    protected ValueRange getValuePerKg() { return new ValueRange(50, 300); }     // PLACEHOLDER price

    @Override
    protected ValueRange getValuePerItem() { return new ValueRange(50, 500); }   // PLACEHOLDER price

    @Override
    public boolean isRepairable() { return true; }
    // canUpcycle() stays false: we do not tell people to take electronics apart at home.
}
