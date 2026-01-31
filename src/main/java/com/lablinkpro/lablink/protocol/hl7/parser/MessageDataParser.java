package com.lablinkpro.lablink.protocol.hl7.parser;

import com.lablinkpro.lablink.protocol.hl7.model.*;

public class MessageDataParser {

    /**
     * MVP parser: supports MSH, PID, OBR, OBX.
     * Ignores out-of-order segments (e.g., OBR before PID, OBX before OBR) instead of failing the message.
     */
    public MessageData decode(Message message) {
        MessageData data = new MessageData();

        MessageData.PatientGroup currentPatient = null;
        MessageData.ObservationGroup currentObservation = null;

        for (Segment s : message.getSegments()) {
            String name = s.getSegmentName();
            if (name == null) continue;

            switch (name) {
                case "MSH" -> data.setMsh(new MSHSegment(s));

                case "PID" -> {
                    // Start a new patient context. Subsequent OBR/OBX segments will be attached to this patient.
                    currentPatient = new MessageData.PatientGroup(new PIDSegment(s));
                    data.addPatient(currentPatient);
                    currentObservation = null;
                }

                case "OBR" -> {
                    if (currentPatient == null) {
                        // Unexpected observation segment without a patient context (OBR before PID).
                        // For the MVP we ignore it instead of failing the whole message.
                        continue;
                    }
                    // Start a new observation context under the current patient.
                    currentObservation = new MessageData.ObservationGroup(new OBRSegment(s));
                    currentPatient.addObservation(currentObservation);
                }

                case "OBX" -> {
                    if (currentObservation == null) {
                        // Result segment without an observation context (OBX before OBR).
                        // For the MVP we ignore it.
                        continue;
                    }
                    currentObservation.addResult(new OBXSegment(s));
                }

                default -> {
                    // Ignore segments not used by the MVP (e.g., PV1, ORC, NTE, etc.).
                }
            }
        }

        return data;
    }
}
