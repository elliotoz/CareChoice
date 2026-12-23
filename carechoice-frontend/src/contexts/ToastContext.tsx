import { createContext, useCallback, useContext, useState, type ReactNode } from 'react';
import { CheckCircle2, X, AlertCircle } from 'lucide-react';

type Toast = { id: number; text: string; kind: 'success' | 'error' };
type ToastContextType = { notify: (text: string, kind?: 'success' | 'error') => void };
const ToastContext = createContext<ToastContextType | null>(null);
let nextId = 1;
export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);
  const dismiss = useCallback((id: number) => setToasts(current => current.filter(toast => toast.id !== id)), []);
  const notify = useCallback((text: string, kind: 'success' | 'error' = 'success') => {
    const id = nextId++;
    setToasts(current => [...current.slice(-3), { id, text, kind }]);
    window.setTimeout(() => dismiss(id), 5200);
  }, [dismiss]);
  return <ToastContext.Provider value={{ notify }}>
    {children}
    <div className="fixed bottom-5 left-4 right-4 sm:left-auto sm:right-6 z-[100] space-y-2 sm:w-[370px]" aria-live="polite">
      {toasts.map(toast => <div key={toast.id} role="status" className="flex items-start gap-3 rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-xl">
        {toast.kind === 'success' ? <CheckCircle2 className="mt-0.5 shrink-0 text-sea" size={20} /> : <AlertCircle className="mt-0.5 shrink-0 text-rose-500" size={20} />}
        <p className="flex-1 text-sm font-medium text-ink leading-6">{toast.text}</p>
        <button type="button" className="text-slate-400 hover:text-ink" aria-label="Dismiss notification" onClick={() => dismiss(toast.id)}><X size={18}/></button>
      </div>)}
    </div>
  </ToastContext.Provider>;
}
export function useToast() {
  const value = useContext(ToastContext);
  if (!value) throw new Error('useToast must be used within ToastProvider');
  return value;
}
