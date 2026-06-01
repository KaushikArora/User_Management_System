import { AlertTriangle, Loader2 } from 'lucide-react'

interface Props {
  title: string
  message: string
  confirmLabel?: string
  isLoading?: boolean
  onConfirm: () => void
  onCancel: () => void
}

export default function ConfirmModal({ title, message, confirmLabel = 'Confirm', isLoading, onConfirm, onCancel }: Props) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in" onClick={onCancel}>
      <div className="glass rounded-2xl p-6 w-full max-w-sm animate-scale-in" onClick={(e) => e.stopPropagation()}>
        <div className="flex items-center gap-3 mb-4">
          <div className="w-10 h-10 rounded-xl bg-danger/10 border border-danger/20 flex items-center justify-center">
            <AlertTriangle className="w-5 h-5 text-danger" />
          </div>
          <h2 className="text-lg font-bold text-surface-100">{title}</h2>
        </div>
        <p className="text-sm text-surface-400 mb-6">{message}</p>
        <div className="flex gap-3">
          <button onClick={onCancel} className="flex-1 py-2.5 rounded-xl border border-surface-700/50 text-surface-300 text-sm font-medium hover:bg-surface-800 transition-colors" id="cancel-delete">Cancel</button>
          <button onClick={onConfirm} disabled={isLoading} className="flex-1 py-2.5 rounded-xl bg-danger hover:bg-danger/80 text-white text-sm font-medium flex items-center justify-center gap-2 disabled:opacity-50 transition-all" id="confirm-delete">
            {isLoading ? <Loader2 className="w-4 h-4 animate-spin" /> : null}
            {isLoading ? 'Deleting...' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  )
}
