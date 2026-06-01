import { useQuery } from '@tanstack/react-query'
import { useAuth } from '../context/AuthContext'
import { usersApi } from '../lib/api'
import { useNavigate } from 'react-router-dom'
import { LogOut, Mail, Phone, Calendar, Loader2, Fingerprint, BadgeCheck } from 'lucide-react'

export default function ProfilePage() {
  const { user: authUser, logout } = useAuth()
  const navigate = useNavigate()

  const { data: p, isLoading } = useQuery({
    queryKey: ['profile', authUser?.userId],
    queryFn: () => usersApi.getById(authUser!.userId),
    enabled: !!authUser?.userId,
  })

  if (isLoading) return <div className="min-h-screen flex items-center justify-center bg-[#09090b]"><Loader2 className="w-6 h-6 animate-spin text-primary-400" /></div>

  return (
    <div className="min-h-screen bg-[#09090b] relative overflow-hidden">
      <div className="orb orb-1" /><div className="orb orb-2" />
      <header className="sticky top-0 z-40 bg-[#09090b]/80 backdrop-blur-xl border-b border-white/[0.06]">
        <div className="max-w-3xl mx-auto px-6 h-16 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-lg bg-primary-500/15 border border-primary-500/25 flex items-center justify-center"><Fingerprint className="w-4 h-4 text-primary-400" /></div>
            <span className="text-base font-bold text-surface-200 tracking-tight">Xebia <span className="text-surface-600 font-normal">/ Profile</span></span>
          </div>
          <button onClick={() => { logout(); navigate('/login') }} className="flex items-center gap-2 px-3 py-1.5 rounded-lg hover:bg-white/[0.05] text-surface-500 hover:text-surface-200 transition-colors text-sm" id="profile-logout"><LogOut className="w-4 h-4" /> Sign out</button>
        </div>
      </header>
      <main className="max-w-xl mx-auto px-6 py-12 relative">
        <div className="glass-card p-8 animate-fade-up">
          <div className="flex flex-col items-center mb-8">
            <div className="w-20 h-20 rounded-2xl bg-primary-500/10 border border-primary-500/20 flex items-center justify-center text-2xl font-bold text-primary-300 mb-4 overflow-hidden">
              {p?.profilePictureUrl ? <img src={p.profilePictureUrl} alt="" className="w-full h-full object-cover" /> : p?.name?.charAt(0)}
            </div>
            <h2 className="text-xl font-bold text-white tracking-tight">{p?.name}</h2>
            <span className={`mt-2 inline-flex items-center gap-1.5 px-3 py-1 rounded-lg text-xs font-medium ${p?.role === 'ADMIN' ? 'bg-warning/10 text-warning' : 'bg-primary-500/10 text-primary-300'}`}>
              <BadgeCheck className="w-3.5 h-3.5" /> {p?.role === 'ADMIN' ? 'Administrator' : 'User'}
            </span>
          </div>
          <div className="space-y-3">
            {[
              { icon: Mail, label: 'Email', value: p?.email },
              { icon: Phone, label: 'Phone', value: p?.contact ? `+91 ${p.contact}` : '—' },
              { icon: BadgeCheck, label: 'Status', value: p?.status },
              { icon: Calendar, label: 'Member since', value: p?.createdAt ? new Date(p.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'long', year: 'numeric' }) : '—' },
            ].map(({ icon: Icon, label, value }) => (
              <div key={label} className="flex items-center gap-4 px-4 py-3.5 rounded-xl bg-white/[0.03] border border-white/[0.06]">
                <Icon className="w-4 h-4 text-primary-400 shrink-0" />
                <div><p className="text-[11px] text-surface-600 uppercase tracking-wider font-medium">{label}</p><p className="text-sm text-surface-200">{value}</p></div>
              </div>
            ))}
          </div>
        </div>
      </main>
    </div>
  )
}
