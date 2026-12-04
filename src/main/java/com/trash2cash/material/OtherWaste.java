package com.trash2cash.material;

import com.trash2cash.model.ValueRange;

/** Used when the item is not plastic, paper, glass, metal or electronic. */
public class OtherWaste extends WasteMaterial {

    public OtherWaste() {
        super("Other waste");
    }

    @Override
    public boolean isGenerallyRecyclable() { return false; }

    @Override
    public String getRecyclingInstructions() {
        return "Ask your local waste office if this kind of item has a special drop-off.";
    }

    @Override
    public String getDisposalGuidance() {
        return "Put it in general waste following your local rules. If it is dangerous "
             + "(chemicals, paint, medicine), ask your local waste office first.";
    }

    @Override
    protected ValueRange getValuePerKg() { return new ValueRange(0, 0); }
    @Override
    protected ValueRange getValuePerItem() { return new ValueRange(0, 0); }
}
