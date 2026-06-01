import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { updateUserSchema, type UpdateUserFormData } from '../lib/validations'
import { usersApi } from '../lib/api'
import { useQueryClient } from '@tanstack/react-query'
import type { User, ApiError } from '../types'
import type { AxiosError } from '../lib/api'
import { X, Loader2, ArrowRight } from 'lucide-react'

interface Props { user: User | null; onClose: () => void }

export default function EditUserModal({ user, onClose }: Props) {
  const queryClient = useQueryClient()
  const [serverError, setServerError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const { register, handleSubmit, formState: { errors } } = useForm<UpdateUserFormData>({
    resolver: zodResolver(updateUserSchema),
    defaultValues: user ? { name: user.name, email: user.email, contact: user.contact, role: user.role } : { role: 'USER' },
  })

  const onSubmit = async (data: UpdateUserFormData) => {
    setServerError('')
    setIsSubmitting(true)
    try {
      if (user) await usersApi.update(user.id, data)
      queryClient.invalidateQueries({ queryKey: ['users'] })
      queryClient.invalidateQueries({ queryKey: ['stats'] })
      onClose()
    } catch (err) {
      setServerError((err as AxiosError<ApiError>).response?.data?.message || 'Failed')
    } finally { setIsSubmitting(false) }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm animate-fade-in" onClick={onClose}>
      <div className="glass-card p-6 w-full max-w-md animate-scale-in" onClick={(e) => e.stopPropagation()}>
        <div className="flex items-center justify-between mb-5">
          <h2 className="text-lg font-bold text-white tracking-tight">{user ? 'Edit User' : 'Add User'}</h2>
          <button onClick={onClose} className="p-1.5 rounded-lg hover:bg-white/[0.06] text-surface-500 transition-colors" id="close-modal"><X className="w-4 h-4" /></button>
        </div>
        {serverError && <div className="mb-4 px-4 py-3 rounded-xl bg-danger/10 border border-danger/20 text-danger text-sm">{serverError}</div>}
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" id="edit-user-form">
          <div>
            <label htmlFor="edit-name" className="block text-[13px] font-medium text-surface-400 mb-1.5">Name</label>
            <input id="edit-name" {...register('name')} className="input-field" />
            {errors.name && <p className="mt-1 text-xs text-danger">{errors.name.message}</p>}
          </div>
          <div>
            <label htmlFor="edit-email" className="block text-[13px] font-medium text-surface-400 mb-1.5">Email</label>
            <input id="edit-email" type="email" {...register('email')} className="input-field" />
            {errors.email && <p className="mt-1 text-xs text-danger">{errors.email.message}</p>}
          </div>
          <div>
            <label htmlFor="edit-contact" className="block text-[13px] font-medium text-surface-400 mb-1.5">Contact</label>
            <input id="edit-contact" {...register('contact')} className="input-field" maxLength={10} />
            {errors.contact && <p className="mt-1 text-xs text-danger">{errors.contact.message}</p>}
          </div>
          <div>
            <label htmlFor="edit-role" className="block text-[13px] font-medium text-surface-400 mb-1.5">Role</label>
            <select id="edit-role" {...register('role')} className="input-field">
              <option value="USER">User</option><option value="ADMIN">Admin</option>
            </select>
          </div>
          <div className="flex gap-3 pt-1">
            <button type="button" onClick={onClose} className="flex-1 py-2.5 rounded-xl border border-white/[0.08] text-surface-400 text-sm font-medium hover:bg-white/[0.04] transition-colors">Cancel</button>
            <button type="submit" disabled={isSubmitting} className="flex-1 btn-primary" id="save-user-btn">
              {isSubmitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <ArrowRight className="w-4 h-4" />} {isSubmitting ? 'Saving…' : 'Save'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
