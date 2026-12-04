package com.trash2cash.material;

import com.trash2cash.model.ValueRange;

public class MetalMaterial extends WasteMaterial {

    public MetalMaterial() {
        super("Metal");
    }

    @Override
    public boolean isGenerallyRecyclable() { return true; }

    @Override
    public String getRecyclingInstructions() {
        return "Rinse food cans and drinks cans and let them dry. Be careful with sharp edges. "
             + "Scrap metal can often be sold to a junk shop.";
    }

    @Override
    public String getDisposalGuidance() {
        return "Metal that cannot be sold or recycled should go to the place your local rules "
             + "name for bulky or sharp waste.";
    }

    @Override
    protected ValueRange getValuePerKg() { return new ValueRange(20, 80); }      // PLACEHOLDER price

    @Override
    protected ValueRange getValuePerItem() { return new ValueRange(2, 10); }     // PLACEHOLDER price

    @Override
    public boolean canUpcycle() { return true; }

    @Override
    public boolean isRepairable() { return true; }

    @Override
    public String getUpcycleIdeas() { return "Pencil holders, small planters, lanterns, wall organizers."; }

    @Override
    public String getUpcycleSearchWords() { return "tin can upcycle craft"; }
}
