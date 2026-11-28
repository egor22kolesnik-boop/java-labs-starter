package edu.course.lab04;

import java.util.Objects;

public final class SampleId {
    private final String datasetName;
    private final int observationNumber;

    public SampleId(String datasetName, int observationNumber) {
        this.datasetName = datasetName;
        this.observationNumber = observationNumber;
    }

    @Override
    public boolean equals(Object other) {
        if (other instanceof SampleId id) {
            return Objects.equals(datasetName, id.datasetName)
                    && observationNumber == id.observationNumber;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(datasetName, observationNumber);
    }
}
