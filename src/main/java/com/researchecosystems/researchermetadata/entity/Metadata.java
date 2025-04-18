package com.researchecosystems.researchermetadata.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@Setter
@Getter
@NoArgsConstructor
public class Metadata {
    private List<MetadataValue> values;

    public void addValue(MetadataValue value) {
        values.add(value);
    }
}
