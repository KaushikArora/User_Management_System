import { useState, useRef } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { registerSchema, type RegisterFormData } from '../lib/validations'
import { usersApi } from '../lib/api'
import { Eye, EyeOff, ArrowRight, Loader2, Fingerprint, Upload, X, CheckCircle2, Check } from 'lucide-react'
import type { AxiosError } from '../lib/api'
import type { ApiError } from '../types'

export default function RegisterPage() {
  const navigate = useNavigate()
  const fileInputRef = useRef<HTMLInputElement>(null)
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirm, setShowConfirm] = useState(false)
  const [serverError, setServerError] = useState('')
  const [success, setSuccess] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [profilePicture, setProfilePicture] = useState<File | null>(null)
  const [previewUrl, setPreviewUrl] = useState<string | null>(null)

  const { register, handleSubmit, formState: { errors }, watch } = useForm<RegisterFormData>({
    resolver: zodResolver(registerSchema),
    defaultValues: { role: 'USER' },
  })

  const password = watch('password', '')
  const checks = [
    { ok: password.length >= 8, label: '8+ characters' },
    { ok: /[A-Z]/.test(password), label: 'Uppercase' },
    { ok: /\d/.test(password), label: 'Number' },
    { ok: /[^A-Za-z0-9]/.test(password), label: 'Special char' },
  ]

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    if (file.size > 5 * 1024 * 1024) { setServerError('File must be under 5MB'); return }
    const allowed = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp', 'image/gif']
    if (!allowed.includes(file.type)) { setServerError('Only image files allowed'); return }
    setProfilePicture(file)
    setPreviewUrl(URL.createObjectURL(file))
    setServerError('')
  }

  const onSubmit = async (data: RegisterFormData) => {
    setServerError('')
    setIsSubmitting(true)
    try {
      await usersApi.register(data, profilePicture || undefined)
      setSuccess(true)
      setTimeout(() => navigate('/login'), 2000)
    } catch (err) {
      const axiosErr = err as AxiosError<ApiError>
      setServerError(axiosErr.response?.data?.validationErrors
        ? Object.values(axiosErr.response.data.validationErrors).join('. ')
        : axiosErr.response?.data?.message || 'Registration failed.')
    } finally { setIsSubmitting(false) }
  }

  if (success) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#09090b]">
        <div className="glass-card p-10 text-center animate-scale-in max-w-sm">
          <div className="w-16 h-16 rounded-full bg-success/10 border border-success/20 flex items-center justify-center mx-auto mb-4">
            <CheckCircle2 className="w-8 h-8 text-success" />
          </div>
          <h2 className="text-xl font-bold text-white mb-2">Account Created!</h2>
          <p className="text-surface-500 text-sm">Redirecting to sign in…</p>
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen flex bg-[#09090b] relative overflow-hidden">
      <div className="orb orb-1" />
      <div className="orb orb-2" />

      {/* Left branding */}
      <div className="hidden lg:flex lg:w-5/12 flex-col justify-center p-12 relative">
        <div className="animate-fade-up">
          <div className="flex items-center gap-3 mb-10">
            <div className="w-10 h-10 rounded-xl bg-primary-500/15 border border-primary-500/30 flex items-center justify-center">
              <Fingerprint className="w-5 h-5 text-primary-400" />
            </div>
            <span className="text-lg font-bold text-surface-200 tracking-tight">Xebia</span>
          </div>
          <h1 className="text-4xl font-extrabold tracking-tight leading-[1.15] text-white mb-4">
            Join the<br /><span className="gradient-text">Platform.</span>
          </h1>
          <p className="text-surface-500 max-w-sm leading-relaxed">
            Create your account to access user management tools, analytics, and team collaboration features.
          </p>
        </div>
      </div>

      {/* Right form */}
      <div className="w-full lg:w-7/12 flex items-center justify-center p-6 sm:p-10">
        <div className="w-full max-w-[480px] animate-fade-up delay-100">
          <div className="flex items-center gap-3 mb-8 lg:hidden">
            <div className="w-9 h-9 rounded-xl bg-primary-500/15 border border-primary-500/30 flex items-center justify-center">
              <Fingerprint className="w-5 h-5 text-primary-400" />
            </div>
            <span className="text-lg font-bold text-surface-200">Xebia UMS</span>
          </div>

          <div className="mb-6">
            <h2 className="text-2xl font-bold text-white tracking-tight mb-1">Create account</h2>
            <p className="text-surface-500 text-sm">Fill in your details to get started</p>
          </div>

          {serverError && (
            <div className="mb-5 px-4 py-3 rounded-xl bg-danger/10 border border-danger/20 text-danger text-sm animate-scale-in" id="register-error">{serverError}</div>
          )}

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" id="register-form">
            {/* Avatar upload */}
            <div className="flex items-center gap-4 mb-2">
              <div className="relative">
                {previewUrl ? (
                  <div className="relative">
                    <img src={previewUrl} alt="Preview" className="w-16 h-16 rounded-2xl object-cover border border-surface-700" />
                    <button type="button" onClick={() => { setProfilePicture(null); setPreviewUrl(null) }}
                      className="absolute -top-1.5 -right-1.5 w-5 h-5 rounded-full bg-surface-800 border border-surface-700 flex items-center justify-center text-surface-400 hover:text-white transition-colors" id="remove-photo">
                      <X className="w-3 h-3" />
                    </button>
                  </div>
                ) : (
                  <button type="button" onClick={() => fileInputRef.current?.click()}
                    className="w-16 h-16 rounded-2xl border border-dashed border-surface-700 hover:border-primary-500/40 flex items-center justify-center transition-colors bg-surface-900/30" id="upload-photo-btn">
                    <Upload className="w-5 h-5 text-surface-600" />
                  </button>
                )}
                <input ref={fileInputRef} type="file" accept="image/*" onChange={handleFileChange} className="hidden" id="profile-picture-input" />
              </div>
              <div>
                <p className="text-sm font-medium text-surface-300">Profile photo</p>
                <p className="text-xs text-surface-600">Optional · Max 5MB</p>
              </div>
            </div>

            {/* Name + Email row */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label htmlFor="reg-name" className="block text-[13px] font-medium text-surface-400 mb-1.5">Full Name</label>
                <input id="reg-name" {...register('name')} className="input-field" placeholder="Gs Dwiwedi" />
                {errors.name && <p className="mt-1 text-xs text-danger">{errors.name.message}</p>}
              </div>
              <div>
                <label htmlFor="reg-email" className="block text-[13px] font-medium text-surface-400 mb-1.5">Email</label>
                <input id="reg-email" type="email" {...register('email')} className="input-field" placeholder="you@xebia.com" />
                {errors.email && <p className="mt-1 text-xs text-danger">{errors.email.message}</p>}
              </div>
            </div>

            {/* Contact + Role row */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label htmlFor="reg-contact" className="block text-[13px] font-medium text-surface-400 mb-1.5">Mobile</label>
                <div className="flex">
                  <span className="inline-flex items-center px-3 rounded-l-xl border border-r-0 border-surface-700/50 bg-surface-900/60 text-surface-500 text-xs font-mono">+91</span>
                  <input id="reg-contact" {...register('contact')} className="input-field rounded-l-none" placeholder="9876543210" maxLength={10} />
                </div>
                {errors.contact && <p className="mt-1 text-xs text-danger">{errors.contact.message}</p>}
              </div>
              <div>
                <label className="block text-[13px] font-medium text-surface-400 mb-1.5">Role</label>
                <div className="grid grid-cols-2 gap-2">
                  {(['USER', 'ADMIN'] as const).map((r) => (
                    <label key={r} htmlFor={`role-${r}`} className="cursor-pointer">
                      <input id={`role-${r}`} type="radio" value={r} {...register('role')} className="peer sr-only" />
                      <div className="py-2.5 px-3 rounded-xl border border-surface-700/50 bg-surface-900/30 text-center text-[13px] text-surface-500 peer-checked:border-primary-500/40 peer-checked:bg-primary-500/10 peer-checked:text-primary-300 transition-all font-medium">
                        {r === 'ADMIN' ? '🛡 Admin' : '👤 User'}
                      </div>
                    </label>
                  ))}
                </div>
                {errors.role && <p className="mt-1 text-xs text-danger">{errors.role.message}</p>}
              </div>
            </div>

            {/* Password */}
            <div>
              <label htmlFor="reg-password" className="block text-[13px] font-medium text-surface-400 mb-1.5">Password</label>
              <div className="relative">
                <input id="reg-password" type={showPassword ? 'text' : 'password'} {...register('password')} className="input-field pr-11" placeholder="••••••••" />
                <button type="button" onClick={() => setShowPassword(!showPassword)} className="absolute right-3 top-1/2 -translate-y-1/2 text-surface-600 hover:text-surface-300 transition-colors p-1">
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
              {errors.password && <p className="mt-1 text-xs text-danger">{errors.password.message}</p>}
              {password.length > 0 && (
                <div className="flex flex-wrap gap-2 mt-2">
                  {checks.map(({ ok, label }) => (
                    <span key={label} className={`inline-flex items-center gap-1 text-[11px] px-2 py-0.5 rounded-full border ${ok ? 'text-success border-success/20 bg-success/5' : 'text-surface-600 border-surface-800 bg-surface-900/30'}`}>
                      {ok ? <Check className="w-3 h-3" /> : <span className="w-3 h-3 rounded-full border border-surface-700 inline-block" />} {label}
                    </span>
                  ))}
                </div>
              )}
            </div>

            {/* Confirm */}
            <div>
              <label htmlFor="reg-confirm" className="block text-[13px] font-medium text-surface-400 mb-1.5">Confirm Password</label>
              <div className="relative">
                <input id="reg-confirm" type={showConfirm ? 'text' : 'password'} {...register('confirmPassword')} className="input-field pr-11" placeholder="••••••••" />
                <button type="button" onClick={() => setShowConfirm(!showConfirm)} className="absolute right-3 top-1/2 -translate-y-1/2 text-surface-600 hover:text-surface-300 transition-colors p-1">
                  {showConfirm ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
              {errors.confirmPassword && <p className="mt-1 text-xs text-danger">{errors.confirmPassword.message}</p>}
            </div>

            <button type="submit" disabled={isSubmitting} className="btn-primary mt-1" id="register-submit">
              {isSubmitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <ArrowRight className="w-4 h-4" />}
              {isSubmitting ? 'Creating…' : 'Create account'}
            </button>
          </form>

          <p className="mt-5 text-center text-sm text-surface-500">
            Already have an account?{' '}
            <Link to="/login" className="text-primary-400 hover:text-primary-300 font-medium transition-colors" id="login-link">Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
