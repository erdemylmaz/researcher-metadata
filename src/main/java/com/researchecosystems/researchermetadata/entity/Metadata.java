package com.researchecosystems.researchermetadata.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@Setter
@Getter
public class Metadata {
    private List<MetadataValue> values;

    public void addValue(MetadataValue value) {
        values.add(value);
    }
}
