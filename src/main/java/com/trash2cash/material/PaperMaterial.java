package com.trash2cash.material;

import com.trash2cash.model.ValueRange;

public class PaperMaterial extends WasteMaterial {

    public PaperMaterial() {
        super("Paper / Cardboard");
    }

    @Override
    public boolean isGenerallyRecyclable() { return true; }

    @Override
    public String getRecyclingInstructions() {
        return "Keep it clean and dry. Flatten boxes. Remove plastic, metal, "
             + "or other non-paper parts where you can.";
    }

    @Override
    public String getDisposalGuidance() {
        return "Paper soaked with grease or food, or wet and moldy paper, usually can't "
             + "be recycled. Put those parts in general waste following your local rules.";
    }

    @Override
    protected ValueRange getValuePerKg() { return new ValueRange(2, 6); }        // PLACEHOLDER price

    @Override
    protected ValueRange getValuePerItem() { return new ValueRange(0.2, 1); }    // PLACEHOLDER price

    @Override
    public boolean canUpcycle() { return true; }

    @Override
    public boolean isDonatable() { return false; }

    @Override
    public String getUpcycleIdeas() { return "Gift boxes, paper beads, seed pots, notebook covers."; }

    @Override
    public String getUpcycleSearchWords() { return "cardboard paper upcycle craft"; }
}
