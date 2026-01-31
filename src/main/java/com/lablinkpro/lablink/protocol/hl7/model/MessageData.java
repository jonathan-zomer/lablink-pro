package com.lablinkpro.lablink.protocol.hl7.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageData {

    @Getter
    @Setter
    private MSHSegment msh;
    private final List<PatientGroup> patients = new ArrayList<>();

    public List<PatientGroup> getPatients() {
        return Collections.unmodifiableList(patients);
    }

    public void addPatient(PatientGroup p) {
        patients.add(p);
    }

    public MessageData filterBySampleId(String sampleId) {
        MessageData out = new MessageData();
        out.setMsh(this.msh);
        for (PatientGroup p : patients) {
            PatientGroup filtered = p.filterBySampleId(sampleId);
            if (!filtered.getObservations().isEmpty()) {
                out.addPatient(filtered);
            }
        }
        return out;
    }

    public static class PatientGroup {
        @Getter
        private final PIDSegment pid;
        private final List<ObservationGroup> observations = new ArrayList<>();

        public PatientGroup(PIDSegment pid) {
            this.pid = pid;
        }

        public List<ObservationGroup> getObservations() {
            return Collections.unmodifiableList(observations);
        }

        public void addObservation(ObservationGroup o) {
            observations.add(o);
        }

        /** Returns a new MessageData containing only OBR groups whose sampleId matches the given value. */
        private PatientGroup filterBySampleId(String sampleId) {
            PatientGroup out = new PatientGroup(this.pid);
            for (ObservationGroup o : observations) {
                if (o.getObr() != null && sampleId != null && sampleId.equals(o.getObr().getSampleId())) {
                    out.addObservation(o);
                }
            }
            return out;
        }
    }

    public static class ObservationGroup {
        @Getter
        private final OBRSegment obr;
        private final List<OBXSegment> results = new ArrayList<>();

        public ObservationGroup(OBRSegment obr) {
            this.obr = obr;
        }

        public List<OBXSegment> getResults() {
            return Collections.unmodifiableList(results);
        }

        public void addResult(OBXSegment obx) {
            results.add(obx);
        }
    }
}
