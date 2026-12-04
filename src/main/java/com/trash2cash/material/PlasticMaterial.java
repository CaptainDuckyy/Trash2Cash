package com.trash2cash.material;

import java.util.Locale;

import com.trash2cash.model.ValueRange;

/** INHERITANCE: a PlasticMaterial IS-A WasteMaterial. */
public class PlasticMaterial extends WasteMaterial {

    public PlasticMaterial() {
        super("Plastic");
    }

    @Override
    public boolean isGenerallyRecyclable() { return true; }

    @Override
    public String getRecyclingInstructions() {
        return "Empty and rinse the item, then let it dry. Check which plastic types "
             + "your local recycling program accepts (look for the number on the item).";
    }

    @Override
    public String getDisposalGuidance() {
        return "If it is dirty, mixed with other materials, or not accepted locally, "
             + "put it in general waste following your local rules.";
    }

    @Override
    protected ValueRange getValuePerKg() { return new ValueRange(5, 15); }       // PLACEHOLDER price

    @Override
    protected ValueRange getValuePerItem() { return new ValueRange(0.5, 2); }    // PLACEHOLDER price

    @Override
    public boolean canUpcycle() { return true; }

    @Override
    public String getUpcycleIdeas() { return "Plant pots, pen holders, bird feeders, storage organizers."; }

    @Override
    public String getUpcycleIdeas(String itemDescription) {
        String description = itemDescription == null ? "" : itemDescription.toLowerCase(Locale.ROOT);
        if (description.matches(".*\\b(bags?|sachets?|wrappers?|plastic film)\\b.*")) {
            return "If clean and intact, reuse as a carry bag, small-bin liner, or lightweight packing material. "
                    + "A flexible bag is not suitable as a pen holder or planter.";
        }
        if (description.matches(".*\\b(cups?|tumblers?)\\b.*")) {
            return "A clean, intact plastic cup can be reused as a pen holder or small organizer.";
        }
        return getUpcycleIdeas();
    }

    @Override
    public String getUpcycleSearchWords() { return "plastic bottle upcycle craft"; }
}
