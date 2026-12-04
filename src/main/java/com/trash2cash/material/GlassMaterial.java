package com.trash2cash.material;

import com.trash2cash.model.ValueRange;

public class GlassMaterial extends WasteMaterial {

    public GlassMaterial() {
        super("Glass");
    }

    @Override
    public boolean isGenerallyRecyclable() { return true; }

    @Override
    public String getRecyclingInstructions() {
        return "Empty and rinse the item and take off the lid. Do not mix it with mirrors, "
             + "light bulbs or ceramics unless your local program accepts them.";
    }

    @Override
    public String getDisposalGuidance() {
        return "Wrap broken glass in thick paper or cardboard and label it, so nobody gets cut. "
             + "Then follow your local rules for glass.";
    }

    @Override
    protected ValueRange getValuePerKg() { return new ValueRange(1, 3); }        // PLACEHOLDER price

    @Override
    protected ValueRange getValuePerItem() { return new ValueRange(0.5, 2); }    // PLACEHOLDER price

    @Override
    public boolean canUpcycle() { return true; }

    @Override
    public String getUpcycleIdeas() { return "Candle jars, vases, storage jars, lanterns."; }

    @Override
    public String getUpcycleSearchWords() { return "glass jar upcycle craft"; }
}
