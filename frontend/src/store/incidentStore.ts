import { create } from 'zustand';
import { Incident } from '../types';

interface IncidentState {
  incidents: Incident[];
  selectedIncident: Incident | null;
  setIncidents: (incidents: Incident[]) => void;
  selectIncident: (incident: Incident | null) => void;
  updateIncidentInList: (updated: Incident) => void;
}

export const useIncidentStore = create<IncidentState>((set) => ({
  incidents: [],
  selectedIncident: null,
  setIncidents: (incidents) => set({ incidents }),
  selectIncident: (incident) => set({ selectedIncident: incident }),
  updateIncidentInList: (updated) =>
    set((state) => ({
      incidents: state.incidents.map((i) => (i.id === updated.id ? updated : i)),
      selectedIncident: state.selectedIncident?.id === updated.id ? updated : state.selectedIncident,
    })),
}));
