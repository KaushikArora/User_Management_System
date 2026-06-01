import { useState, useCallback } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { usersApi } from '../lib/api'
import { useAuth } from '../context/AuthContext'
import type { User } from '../types'
import type { AxiosError } from '../lib/api'
import { useNavigate } from 'react-router-dom'
import { Users, Shield, UserCheck, UserX, Search, Plus, Pencil, ToggleLeft, ToggleRight, Trash2, LogOut, Loader2, ChevronLeft, ChevronRight, Fingerprint } from 'lucide-react'
import EditUserModal from '../components/EditUserModal'
import ConfirmModal from '../components/ConfirmModal'

type FilterTab = 'all' | 'admins' | 'users' | 'active' | 'disabled'

export default function AdminDashboard() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [activeTab, setActiveTab] = useState<FilterTab>('all')
  const [editUser, setEditUser] = useState<User | null>(null)
  const [deleteUser, setDeleteUser] = useState<User | null>(null)

  const getFilters = useCallback(() => {
    const p: Record<string, string | number> = { page, size: 10 }
    if (search) p.search = search
    if (activeTab === 'admins') p.role = 'ADMIN'
    if (activeTab === 'users') p.role = 'USER'
    if (activeTab === 'active') p.status = 'ACTIVE'
    if (activeTab === 'disabled') p.status = 'DISABLED'
    return p
  }, [page, search, activeTab])

  const { data: stats } = useQuery({ queryKey: ['stats'], queryFn: usersApi.getStats })
  const { data: usersPage, isLoading } = useQuery({ queryKey: ['users', page, search, activeTab], queryFn: () => usersApi.getAll(getFilters()) })

  const invalidate = () => { queryClient.invalidateQueries({ queryKey: ['users'] }); queryClient.invalidateQueries({ queryKey: ['stats'] }) }
  const toggleMut = useMutation({ mutationFn: usersApi.toggleStatus, onSuccess: invalidate })
  const deleteMut = useMutation({ mutationFn: usersApi.delete, onSuccess: () => { invalidate(); setDeleteUser(null) } })

  const statCards = [
    { label: 'Total Users', val: stats?.totalUsers ?? 0, icon: Users, accent: 'text-primary-400', bg: 'bg-primary-500/8 border-primary-500/15' },
    { label: 'Active', val: stats?.activeUsers ?? 0, icon: UserCheck, accent: 'text-success', bg: 'bg-success/8 border-success/15' },
    { label: 'Disabled', val: stats?.disabledUsers ?? 0, icon: UserX, accent: 'text-danger', bg: 'bg-danger/8 border-danger/15' },
    { label: 'Admins', val: stats?.adminUsers ?? 0, icon: Shield, accent: 'text-warning', bg: 'bg-warning/8 border-warning/15' },
  ]

  const tabs: { key: FilterTab; label: string }[] = [
    { key: 'all', label: 'All' }, { key: 'admins', label: 'Admins' }, { key: 'users', label: 'Users' }, { key: 'active', label: 'Active' }, { key: 'disabled', label: 'Disabled' },
  ]

  return (
    <div className="min-h-screen bg-[#09090b]">
      {/* Header */}
      <header className="sticky top-0 z-40 bg-[#09090b]/80 backdrop-blur-xl border-b border-white/[0.06]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-lg bg-primary-500/15 border border-primary-500/25 flex items-center justify-center">
              <Fingerprint className="w-4 h-4 text-primary-400" />
            </div>
            <span className="text-base font-bold text-surface-200 tracking-tight">Xebia <span className="text-surface-600 font-normal">/ Dashboard</span></span>
          </div>
          <div className="flex items-center gap-3">
            <div className="hidden sm:flex items-center gap-2 px-3 py-1.5 rounded-full bg-white/[0.04] border border-white/[0.06]">
              <div className="w-6 h-6 rounded-full bg-primary-500/20 flex items-center justify-center text-[11px] font-bold text-primary-300">{user?.name?.charAt(0)}</div>
              <span className="text-xs text-surface-400">{user?.name}</span>
            </div>
            <button onClick={() => { logout(); navigate('/login') }} className="p-2 rounded-lg hover:bg-white/[0.05] text-surface-500 hover:text-surface-200 transition-colors" id="logout-btn">
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
        {/* Stats */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 animate-fade-up">
          {statCards.map((s) => (
            <div key={s.label} className={`rounded-2xl p-5 border ${s.bg} transition-colors hover:bg-white/[0.04]`}>
              <s.icon className={`w-5 h-5 ${s.accent} mb-3`} />
              <p className="text-2xl font-bold text-white tracking-tight">{s.val}</p>
              <p className="text-xs text-surface-500 mt-1">{s.label}</p>
            </div>
          ))}
        </div>

        {/* Controls */}
        <div className="flex flex-col sm:flex-row gap-3 items-start sm:items-center justify-between animate-fade-up delay-100">
          <div className="relative flex-1 max-w-sm w-full">
            <Search className="absolute left-3.5 top-1/2 -translate-y-1/2 w-4 h-4 text-surface-600" />
            <input type="text" placeholder="Search users…" value={search} onChange={(e) => { setSearch(e.target.value); setPage(0) }}
              className="input-field pl-10" id="search-input" />
          </div>
          <button onClick={() => setEditUser({} as User)} className="btn-primary !w-auto px-5" id="add-user-btn">
            <Plus className="w-4 h-4" /> Add User
          </button>
        </div>

        {/* Tabs */}
        <div className="flex gap-1 p-1 rounded-xl bg-white/[0.03] border border-white/[0.06] w-fit animate-fade-up delay-200">
          {tabs.map((t) => (
            <button key={t.key} onClick={() => { setActiveTab(t.key); setPage(0) }}
              className={`px-4 py-2 rounded-lg text-xs font-medium transition-all ${activeTab === t.key ? 'bg-primary-500/15 text-primary-300 border border-primary-500/25' : 'text-surface-500 hover:text-surface-300 border border-transparent'}`} id={`tab-${t.key}`}>
              {t.label}
            </button>
          ))}
        </div>

        {/* Table */}
        <div className="rounded-2xl border border-white/[0.06] overflow-hidden bg-white/[0.02] animate-fade-up delay-300">
          {isLoading ? (
            <div className="flex items-center justify-center py-20"><Loader2 className="w-5 h-5 animate-spin text-primary-400" /></div>
          ) : !usersPage?.content?.length ? (
            <div className="text-center py-20 text-surface-600"><Users className="w-8 h-8 mx-auto mb-2 opacity-30" /><p className="text-sm">No users found</p></div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead><tr className="border-b border-white/[0.06]">
                    {['User', 'Contact', 'Role', 'Status', 'Joined', 'Actions'].map((h) => (
                      <th key={h} className="px-5 py-3 text-left text-[11px] font-semibold text-surface-500 uppercase tracking-wider">{h}</th>
                    ))}
                  </tr></thead>
                  <tbody className="divide-y divide-white/[0.04]">
                    {usersPage.content.map((u) => (
                      <tr key={u.id} className="hover:bg-white/[0.02] transition-colors group">
                        <td className="px-5 py-3.5">
                          <div className="flex items-center gap-3">
                            <div className="w-8 h-8 rounded-xl bg-primary-500/10 flex items-center justify-center text-xs font-semibold text-primary-300 shrink-0 overflow-hidden">
                              {u.profilePictureUrl ? <img src={u.profilePictureUrl} alt="" className="w-full h-full object-cover" /> : u.name.charAt(0)}
                            </div>
                            <div className="min-w-0">
                              <p className="text-sm font-medium text-surface-100 truncate">{u.name}</p>
                              <p className="text-[11px] text-surface-600 truncate">{u.email}</p>
                            </div>
                          </div>
                        </td>
                        <td className="px-5 py-3.5 text-sm text-surface-400 font-mono text-xs">+91 {u.contact}</td>
                        <td className="px-5 py-3.5">
                          <span className={`inline-flex items-center px-2 py-0.5 rounded-md text-[11px] font-medium ${u.role === 'ADMIN' ? 'bg-warning/10 text-warning' : 'bg-primary-500/10 text-primary-300'}`}>{u.role}</span>
                        </td>
                        <td className="px-5 py-3.5">
                          <span className={`inline-flex items-center gap-1.5 text-[11px] font-medium ${u.status === 'ACTIVE' ? 'text-success' : 'text-danger'}`}>
                            <span className={`w-1.5 h-1.5 rounded-full ${u.status === 'ACTIVE' ? 'bg-success' : 'bg-danger'}`} /> {u.status}
                          </span>
                        </td>
                        <td className="px-5 py-3.5 text-xs text-surface-500">{new Date(u.createdAt).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })}</td>
                        <td className="px-5 py-3.5">
                          <div className="flex items-center gap-0.5 opacity-0 group-hover:opacity-100 transition-opacity">
                            <button onClick={() => setEditUser(u)} className="p-1.5 rounded-lg hover:bg-white/[0.06] text-surface-500 hover:text-primary-400 transition-colors" id={`edit-${u.id}`}><Pencil className="w-3.5 h-3.5" /></button>
                            <button onClick={() => toggleMut.mutate(u.id)} disabled={u.id === user?.userId} className="p-1.5 rounded-lg hover:bg-white/[0.06] text-surface-500 hover:text-warning transition-colors disabled:opacity-20" id={`toggle-${u.id}`}>
                              {u.status === 'ACTIVE' ? <ToggleRight className="w-3.5 h-3.5" /> : <ToggleLeft className="w-3.5 h-3.5" />}
                            </button>
                            <button onClick={() => setDeleteUser(u)} disabled={u.id === user?.userId} className="p-1.5 rounded-lg hover:bg-white/[0.06] text-surface-500 hover:text-danger transition-colors disabled:opacity-20" id={`delete-${u.id}`}><Trash2 className="w-3.5 h-3.5" /></button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              {usersPage.totalPages > 1 && (
                <div className="flex items-center justify-between px-5 py-3 border-t border-white/[0.06]">
                  <p className="text-[11px] text-surface-600">Page {usersPage.number + 1} of {usersPage.totalPages}</p>
                  <div className="flex gap-1">
                    <button onClick={() => setPage(p => Math.max(0, p - 1))} disabled={usersPage.first} className="p-1.5 rounded-lg hover:bg-white/[0.05] text-surface-500 disabled:opacity-20" id="prev-page"><ChevronLeft className="w-4 h-4" /></button>
                    <button onClick={() => setPage(p => p + 1)} disabled={usersPage.last} className="p-1.5 rounded-lg hover:bg-white/[0.05] text-surface-500 disabled:opacity-20" id="next-page"><ChevronRight className="w-4 h-4" /></button>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </main>

      {editUser && <EditUserModal user={editUser.id ? editUser : null} onClose={() => setEditUser(null)} />}
      {deleteUser && <ConfirmModal title="Delete User" message={`Permanently delete "${deleteUser.name}"? This cannot be undone.`} confirmLabel="Delete" isLoading={deleteMut.isPending} onConfirm={() => deleteMut.mutate(deleteUser.id)} onCancel={() => setDeleteUser(null)} />}
    </div>
  )
}
